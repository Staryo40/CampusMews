package com.staryo.campusmews.common.ui.modifier

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// the mocks' hand-drawn line, a 200 × 12 path stretched under the text; leave ~9 dp below for it
fun Modifier.drawnUnderline(
    color: Color,
    strokeWidth: Dp = 2.2.dp,
): Modifier =
    drawWithContent {
        drawContent()
        val width = size.width + 8.dp.toPx()
        val sx = width / 200f
        val sy = 12.dp.toPx() / 12f
        val path =
            Path().apply {
                moveTo(2f * sx, 7f * sy)
                cubicTo(30f * sx, 3f * sy, 52f * sx, 10f * sy, 80f * sx, 6f * sy)
                cubicTo(108f * sx, 2f * sy, 130f * sx, 3f * sy, 158f * sx, 7f * sy)
                cubicTo(186f * sx, 11f * sy, 186f * sx, 9f * sy, 198f * sx, 5f * sy)
            }
        translate(-2.dp.toPx(), size.height - 3.dp.toPx()) {
            drawPath(path, color, style = Stroke(strokeWidth.toPx(), cap = StrokeCap.Round))
        }
    }
