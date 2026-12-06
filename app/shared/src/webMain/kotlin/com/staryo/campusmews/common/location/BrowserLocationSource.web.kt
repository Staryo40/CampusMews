package com.staryo.campusmews.common.location

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val POLL_MILLIS = 1_000L

// the browser asks by itself the first time the page watches, so it only watches once allowed or after Turn on location
class BrowserLocationSource : LocationSource {
    private val _location = MutableStateFlow<LocationFix>(LocationFix.Off)
    override val location: StateFlow<LocationFix> = _location.asStateFlow()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var polling: Job? = null

    init {
        queryPermission()
        scope.launch {
            _location.subscriptionCount.map { it > 0 }.distinctUntilChanged().collect { watched ->
                polling?.cancel()
                if (watched) polling = scope.launch { poll() }
            }
        }
    }

    fun turnOn() {
        startWatch()
    }

    private suspend fun poll() {
        while (scope.isActive) {
            if (permissionState() == "granted") startWatch()
            _location.value = currentFix()
            delay(POLL_MILLIS)
        }
    }

    private fun currentFix(): LocationFix =
        when (watchState()) {
            "at" -> {
                val at = GeoLocation(watchLatitude(), watchLongitude())
                if (watchAccuracy() <= FUZZY_METRES) LocationFix.At(at) else LocationFix.Fuzzy(at)
            }

            "finding" -> {
                LocationFix.Finding
            }

            else -> {
                LocationFix.Off
            }
        }
}

// the page keeps the latest answer on window.cmLoc, read back by polling, so no callbacks cross into Kotlin
private fun startWatch(): Unit =
    js(
        """(function() {
        if ((window.cmLoc && window.cmLoc.state !== 'off') || !navigator.geolocation) return;
        window.cmLoc = { state: 'finding' };
        navigator.geolocation.watchPosition(
            function(p) { window.cmLoc = { state: 'at', lat: p.coords.latitude, lng: p.coords.longitude, acc: p.coords.accuracy }; },
            function(e) { if (e.code === 1) window.cmLoc = { state: 'off' }; },
            { enableHighAccuracy: true, maximumAge: 5000 }
        );
    })()""",
    )

private fun queryPermission(): Unit =
    js(
        """(function() {
        if (!navigator.permissions) return;
        navigator.permissions.query({ name: 'geolocation' }).then(function(r) {
            window.cmLocPermission = r.state;
            r.onchange = function() { window.cmLocPermission = r.state; };
        }).catch(function() {});
    })()""",
    )

private fun permissionState(): String = js("window.cmLocPermission || 'unknown'")

private fun watchState(): String = js("(window.cmLoc && window.cmLoc.state) || 'off'")

private fun watchLatitude(): Double = js("window.cmLoc.lat")

private fun watchLongitude(): Double = js("window.cmLoc.lng")

private fun watchAccuracy(): Float = js("window.cmLoc.acc")
