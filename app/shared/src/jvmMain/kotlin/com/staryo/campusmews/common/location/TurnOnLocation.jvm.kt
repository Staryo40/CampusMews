package com.staryo.campusmews.common.location

import androidx.compose.runtime.Composable

// the desktop app never catches, so it never asks
@Composable
actual fun rememberTurnOnLocation(): () -> Unit = {}
