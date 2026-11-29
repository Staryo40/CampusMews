package com.staryo.campusmews.common.ui.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

private val PaperShadowColor = Color(0x803C2814)

fun Modifier.paperShadow(shape: Shape): Modifier =
    dropShadow(shape, Shadow(radius = 18.dp, spread = (-10).dp, color = PaperShadowColor, offset = DpOffset(0.dp, 8.dp)))
