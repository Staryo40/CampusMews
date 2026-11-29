package com.staryo.campusmews.common.ui.theme

import androidx.compose.runtime.Composable

// the apps load fonts before the first frame; web fetches them, so the splash waits
@Composable
expect fun rememberFontsReady(): Boolean
