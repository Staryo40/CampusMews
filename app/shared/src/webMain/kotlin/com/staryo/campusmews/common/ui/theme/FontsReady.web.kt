package com.staryo.campusmews.common.ui.theme

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont

@OptIn(ExperimentalResourceApi::class)
@Composable
actual fun rememberFontsReady(): Boolean {
    val fonts = campusFonts.map { preloadFont(it.resource, it.weight, variationSettings = it.variationSettings) }
    
    return fonts.all { it.value != null }
}
