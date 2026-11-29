package com.staryo.campusmews.common.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberReducedMotion(): Boolean = remember { prefersReducedMotion() }

private fun prefersReducedMotion(): Boolean = js("window.matchMedia('(prefers-reduced-motion: reduce)').matches")
