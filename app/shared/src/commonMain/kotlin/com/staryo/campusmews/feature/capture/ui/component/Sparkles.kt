package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.theme.CampusTheme

private const val CYCLE_MILLIS = 2400

// x, y (dp from the polaroid's top left), size, paper white (else sun), delay in seconds; from the reveal mock
private class Star(
    val x: Float,
    val y: Float,
    val size: Float,
    val white: Boolean,
    val delay: Float,
)

private val Stars =
    listOf(
        Star(-29f, 80f, 24f, white = false, delay = 0f),
        Star(271f, 0f, 18f, white = true, delay = 0.6f),
        Star(279f, 410f, 20f, white = false, delay = 1.2f),
        Star(-19f, 270f, 16f, white = true, delay = 1.7f),
        Star(241f, -44f, 14f, white = false, delay = 2.0f),
        Star(11f, 410f, 14f, white = true, delay = 0.9f),
    )

// four-point sparkles twinkling round the revealed polaroid; none with reduced motion
@Composable
fun Sparkles(modifier: Modifier = Modifier) {
    if (CampusTheme.reducedMotion) return
    val colors = CampusTheme.colors
    val transition = rememberInfiniteTransition()
    val time by transition.animateFloat(0f, CYCLE_MILLIS.toFloat(), infiniteRepeatable(tween(CYCLE_MILLIS, easing = LinearEasing)))

    Canvas(modifier) {
        for (star in Stars) {
            val phase = ((time / CYCLE_MILLIS - star.delay * 1000 / CYCLE_MILLIS) % 1f + 1f) % 1f
            drawStar(star, twinkleOf(phase), if (star.white) colors.card else colors.sun, colors.ink)
        }
    }
}

// 0 → 1 between 40% and 60% of the cycle, back to 0 at the ends
private fun twinkleOf(phase: Float): Float =
    when {
        phase < 0.4f -> phase / 0.4f
        phase <= 0.6f -> 1f
        else -> (1f - phase) / 0.4f
    }

private fun DrawScope.drawStar(
    star: Star,
    amount: Float,
    fill: Color,
    ink: Color,
) {
    if (amount <= 0f) return
    val unit = star.size.dp.toPx() / 24
    val path =
        Path().apply {
            moveTo(12f, 1f)
            cubicTo(13f, 9f, 15f, 11f, 23f, 12f)
            cubicTo(15f, 13f, 13f, 15f, 12f, 23f)
            cubicTo(11f, 15f, 9f, 13f, 1f, 12f)
            cubicTo(9f, 11f, 11f, 9f, 12f, 1f)
            close()
        }
    val grow = 0.4f + 0.6f * amount

    translate(star.x.dp.toPx(), star.y.dp.toPx()) {
        scale(unit * grow, unit * grow, pivot = Offset.Zero) {
            rotate(20f * amount, pivot = Offset(12f, 12f)) {
                drawPath(path, fill, alpha = amount)
                drawPath(path, ink, alpha = amount, style = Stroke(1.2f, join = StrokeJoin.Round))
            }
        }
    }
}
