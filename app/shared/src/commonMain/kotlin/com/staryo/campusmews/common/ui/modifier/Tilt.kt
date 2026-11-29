package com.staryo.campusmews.common.ui.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

// only for active states and paper objects
fun Modifier.tilt(degrees: Float): Modifier = graphicsLayer { rotationZ = degrees }
