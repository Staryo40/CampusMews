package com.staryo.campusmews.common.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.paw_trail_loading
import com.staryo.campusmews.common.ui.theme.CampusTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.math.min

private const val CYCLE_MILLIS = 2400
private const val STEP_MILLIS = 300
private const val VIEW_WIDTH = 220f
private const val VIEW_HEIGHT = 46f

// pad centres in the mocks' 220 × 46 trail; toes are offsets from the pad before the print turns to face right
private val Pads = listOf(Offset(30f, 30f), Offset(70f, 16f), Offset(110f, 30f), Offset(150f, 16f), Offset(190f, 30f))
private val Toes = listOf(Offset(-8f, -9f), Offset(-3f, -13f), Offset(3f, -13f), Offset(8f, -9f))
private val RestingOpacity = listOf(0.12f, 0.4f, 0.75f, 0.12f, 0.12f)

@Composable
fun PawTrail(
    modifier: Modifier = Modifier,
    color: Color = CampusTheme.colors.ink,
) {
    val description = stringResource(Res.string.paw_trail_loading)
    val time =
        if (CampusTheme.reducedMotion) {
            null
        } else {
            rememberInfiniteTransition().animateFloat(
                0f,
                CYCLE_MILLIS.toFloat(),
                infiniteRepeatable(tween(CYCLE_MILLIS, easing = LinearEasing)),
            )
        }

    Canvas(modifier.size(110.dp, 23.dp).semantics { contentDescription = description }) {
        val scale = min(size.width / VIEW_WIDTH, size.height / VIEW_HEIGHT)
        Pads.forEachIndexed { i, pad ->
            val alpha = time?.let { opacityAt((it.value - i * STEP_MILLIS).mod(CYCLE_MILLIS.toFloat())) } ?: RestingOpacity[i]
            drawPrint(pad, scale, color.copy(alpha = alpha))
        }
    }
}

// the mocks' keyframes: faint, lit at 12 %, fading through 60 %, faint again
private fun opacityAt(millis: Float): Float {
    val p = millis / CYCLE_MILLIS

    return when {
        p < 0.12f -> lerp(0.12f, 0.75f, p / 0.12f)
        p < 0.6f -> lerp(0.75f, 0.3f, (p - 0.12f) / 0.48f)
        else -> lerp(0.3f, 0.12f, (p - 0.6f) / 0.4f)
    }
}

private fun lerp(
    from: Float,
    to: Float,
    t: Float,
) = from + (to - from) * t

// turned a quarter clockwise, so a toe at (x, y) lands at (-y, x) and each ellipse swaps its radii
private fun DrawScope.drawPrint(
    pad: Offset,
    scale: Float,
    color: Color,
) {
    drawEllipse(pad, 6.8f, 7.6f, scale, color)
    for (toe in Toes) {
        drawEllipse(pad + Offset(-toe.y, toe.x), 4.5f, 3.6f, scale, color)
    }
}

private fun DrawScope.drawEllipse(
    centre: Offset,
    rx: Float,
    ry: Float,
    scale: Float,
    color: Color,
) {
    drawOval(color, Offset((centre.x - rx) * scale, (centre.y - ry) * scale), Size(2 * rx * scale, 2 * ry * scale))
}

@Preview
@Composable
private fun PawTrailPreview() {
    CampusTheme {
        Column {
            PawTrail(Modifier.size(220.dp, 46.dp))
            PawTrail()
        }
    }
}
