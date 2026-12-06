package com.staryo.campusmews.common.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationListenerCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.location.LocationRequestCompat
import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private const val INTERVAL_MILLIS = 2_000L

// a rougher fix doesn't replace a sharp one younger than this
private const val KEEP_SHARP_MILLIS = 10_000L

// GPS and network fixes, only while a screen is listening; approximate-only counts as off
class AndroidLocationSource(
    private val context: Context,
) : LocationSource {
    private val manager = context.getSystemService(LocationManager::class.java)
    private val _location = MutableStateFlow<LocationFix>(LocationFix.Off)
    override val location: StateFlow<LocationFix> = _location.asStateFlow()
    private val listener = LocationListenerCompat(::onFix)
    private var watched = false
    private var listening = false
    private var sharpAt = 0L

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.Main).launch {
            _location.subscriptionCount.map { it > 0 }.distinctUntilChanged().collect {
                watched = it
                refresh()
            }
        }
    }

    val allowed: Boolean
        get() = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    val switchedOn: Boolean get() = LocationManagerCompat.isLocationEnabled(manager)

    override fun refresh() {
        val usable = allowed && switchedOn

        if (!usable) _location.value = LocationFix.Off
        if (!usable || !watched) {
            stop()
            return
        }
        if (!listening) start()
    }

    private fun start() {
        val request = LocationRequestCompat.Builder(INTERVAL_MILLIS).setQuality(LocationRequestCompat.QUALITY_HIGH_ACCURACY).build()

        listening = true
        if (_location.value == LocationFix.Off) _location.value = LocationFix.Finding
        try {
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .filter { it in manager.allProviders }
                .forEach {
                    LocationManagerCompat.requestLocationUpdates(
                        manager,
                        it,
                        request,
                        ContextCompat.getMainExecutor(context),
                        listener,
                    )
                }
        } catch (_: SecurityException) {
            listening = false
            _location.value = LocationFix.Off
        }
    }

    private fun stop() {
        if (!listening) return
        LocationManagerCompat.removeUpdates(manager, listener)
        listening = false
    }

    private fun onFix(fix: Location) {
        val at = GeoLocation(fix.latitude, fix.longitude)
        val sharp = fix.hasAccuracy() && fix.accuracy <= FUZZY_METRES
        val now = System.currentTimeMillis()

        if (sharp) {
            sharpAt = now
            _location.value = LocationFix.At(at)
        } else if (now - sharpAt > KEEP_SHARP_MILLIS) {
            _location.value = LocationFix.Fuzzy(at)
        }
    }
}
