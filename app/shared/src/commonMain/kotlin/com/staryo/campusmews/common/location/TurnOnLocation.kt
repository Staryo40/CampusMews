package com.staryo.campusmews.common.location

import androidx.compose.runtime.Composable

// "Turn on location": asks for the permission, or opens the settings when asking can't help
@Composable
expect fun rememberTurnOnLocation(): () -> Unit
