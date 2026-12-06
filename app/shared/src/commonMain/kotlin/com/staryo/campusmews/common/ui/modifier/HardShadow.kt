package com.staryo.campusmews.common.ui.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

// only on pressable things
fun Modifier.hardShadow(
    shape: Shape,
    color: Color,
    offset: Dp,
): Modifier = dropShadow(shape, Shadow(radius = 0.dp, color = color, offset = DpOffset(offset, offset)))
