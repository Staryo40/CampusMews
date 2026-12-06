package com.staryo.campusmews.common.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.staryo.campusmews.common.ui.theme.CampusTheme
import kotlinx.coroutines.delay

private const val SHOW_AFTER_MILLIS = 1000L
private const val SWEEP_MILLIS = 1800
private const val REST_MILLIS = 700
private const val BAND_WIDTH = 0.6f
private const val BAND_ALPHA = 0.55f

// blank for the first second, so quick loads never flash; blocks shown together shimmer together
@Composable
fun Skeleton(
    modifier: Modifier = Modifier,
    shape: Shape = CampusTheme.shapes.sticker,
) {
    val colors = CampusTheme.colors
    var shown by remember { mutableStateOf(false) }
    val sweep =
        if (CampusTheme.reducedMotion) {
            null
        } else {
            rememberInfiniteTransition().animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        keyframes {
                            durationMillis = SWEEP_MILLIS + REST_MILLIS
                            0f at 0 using LinearEasing
                            1f at SWEEP_MILLIS
                        },
                    ),
            )
        }

    LaunchedEffect(Unit) {
        delay(SHOW_AFTER_MILLIS)
        shown = true
    }

    Box(
        modifier.drawBehind {
            if (!shown) return@drawBehind
            val outline = shape.createOutline(size, layoutDirection, this)
            drawOutline(outline, colors.skeleton)
            sweep?.let { drawOutline(outline, bandAt(it.value, size.width, colors.paper)) }
        },
    )
}

// the light band enters from the left edge and leaves past the right one
private fun bandAt(
    progress: Float,
    width: Float,
    light: Color,
): Brush {
    val band = width * BAND_WIDTH
    val start = -band + progress * (width + band)

    return Brush.linearGradient(
        colors = listOf(Color.Transparent, light.copy(alpha = BAND_ALPHA), Color.Transparent),
        start = Offset(start, 0f),
        end = Offset(start + band, 0f),
    )
}

@Preview
@Composable
private fun SkeletonPreview() {
    CampusTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(3) { Skeleton(Modifier.size(100.dp)) }
            }
            Skeleton(Modifier.size(200.dp, 12.dp), shape = CampusTheme.shapes.control)
        }
    }
}
