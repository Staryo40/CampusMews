package com.staryo.campusmews.common.ui.modifier

import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

fun Modifier.inkOutline(
    shape: Shape,
    color: Color,
    width: Dp,
): Modifier = border(width, color, shape)
