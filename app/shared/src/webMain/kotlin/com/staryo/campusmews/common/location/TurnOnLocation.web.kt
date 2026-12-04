package com.staryo.campusmews.common.location

import androidx.compose.runtime.Composable
import org.koin.compose.koinInject

// a browser can't open its own settings; a denied page stays off
@Composable
actual fun rememberTurnOnLocation(): () -> Unit {
    val source = koinInject<LocationSource>()

    return { (source as? BrowserLocationSource)?.turnOn() }
}
