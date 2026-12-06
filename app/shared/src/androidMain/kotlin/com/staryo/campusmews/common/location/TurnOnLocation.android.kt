package com.staryo.campusmews.common.location

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import org.koin.compose.koinInject

private const val ASKED_KEY = "asked"

// asks in the app while that can still help; denied for good opens the app's settings, switched off the phone's
@Composable
actual fun rememberTurnOnLocation(): () -> Unit {
    val source = koinInject<LocationSource>()
    val context = LocalContext.current
    val asked = context.getSharedPreferences("location_permission", Context.MODE_PRIVATE)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { source.refresh() }

    LifecycleResumeEffect(source) {
        source.refresh()
        onPauseOrDispose {}
    }
    val android = source as? AndroidLocationSource ?: return {}

    return {
        val activity = context.findActivity()
        val askable =
            !asked.getBoolean(ASKED_KEY, false) ||
                activity?.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) == true
        when {
            !android.allowed && askable -> {
                asked.edit().putBoolean(ASKED_KEY, true).apply()
                launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }

            !android.allowed -> {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                )
            }

            !android.switchedOn -> {
                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }

            else -> {
                android.refresh()
            }
        }
    }
}

private fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
