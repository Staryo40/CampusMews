package com.staryo.campusmews.common.ui.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

// over the rounded top and down the sides, leaving the bottom edge open (sheets, the tab bar)
fun Modifier.openTopOutline(
    color: Color,
    width: Dp,
    radius: Dp,
): Modifier =
    drawWithContent {
        drawContent()
        val half = width.toPx() / 2
        val r = radius.toPx() - half
        val right = size.width - half
        val path =
            Path().apply {
                moveTo(half, size.height)
                lineTo(half, half + r)
                arcTo(Rect(half, half, half + 2 * r, half + 2 * r), 180f, 90f, forceMoveTo = false)
                lineTo(right - r, half)
                arcTo(Rect(right - 2 * r, half, right, half + 2 * r), 270f, 90f, forceMoveTo = false)
                lineTo(right, size.height)
            }
        drawPath(path, color, style = Stroke(width.toPx()))
    }
