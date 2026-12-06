package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme

// the mocks' frame, proportional to the polaroid's width (262 dp: 12 dp sides, 48 dp strip, 86 dp tape)
private const val SIDE_RATIO = 0.046f
private const val STRIP_RATIO = 0.183f
private const val CAPTION_RATIO = 0.085f
private const val TAPE_WIDTH_RATIO = 0.33f
private const val TAPE_HEIGHT_RATIO = 0.092f
private const val TAPE_TILT = 3f
private const val MIN_CAPTION_SP = 15f

// sepia .55 · saturate .45 · contrast .55 · brightness 1.12, folded into one matrix
internal val MilkyFilter =
    ColorFilter.colorMatrix(
        ColorMatrix().apply {
            setToSaturation(0.35f)
            timesAssign(
                ColorMatrix(
                    floatArrayOf(
                        0.62f,
                        0f,
                        0f,
                        0f,
                        92f,
                        0f,
                        0.6f,
                        0f,
                        0f,
                        84f,
                        0f,
                        0f,
                        0.55f,
                        0f,
                        70f,
                        0f,
                        0f,
                        0f,
                        1f,
                        0f,
                    ),
                ),
            )
        },
    )

// developing swaps the caption for a paw trail; milky is the photo before the reveal (and "not this time")
@Composable
fun Polaroid(
    photo: Painter?,
    modifier: Modifier = Modifier,
    caption: String? = null,
    captionEnd: String? = null,
    wide: Boolean = false,
    milky: Boolean = false,
    developing: Boolean = false,
    tape: Boolean = true,
) {
    val colors = CampusTheme.colors

    BoxWithConstraints(modifier) {
        val width = maxWidth
        val side = width * SIDE_RATIO
        val strip = width * STRIP_RATIO
        val captionSp = with(LocalDensity.current) { (width * CAPTION_RATIO).toSp() }.value.coerceAtLeast(MIN_CAPTION_SP).sp

        Box {
            Column(
                Modifier
                    .fillMaxWidth()
                    .paperShadow(RectangleShape)
                    .background(colors.polaroid)
                    .padding(start = side, end = side, top = side),
            ) {
                Image(
                    photo ?: ColorPainter(colors.line),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = if (milky || developing) MilkyFilter else null,
                    modifier = Modifier.fillMaxWidth().aspectRatio(if (wide) 4f / 3f else 3f / 4f),
                )
                Row(
                    Modifier.fillMaxWidth().height(strip),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (developing) {
                        PawTrail(Modifier.size(width * 0.5f, strip * 0.55f))
                    } else {
                        caption?.let {
                            Text(
                                it,
                                style = CampusTheme.type.hand.copy(fontSize = captionSp),
                                color = colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        captionEnd?.let {
                            Text(
                                it,
                                style = CampusTheme.type.hand.copy(fontSize = captionSp * 0.8f),
                                color = colors.soft,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false).padding(start = 4.dp),
                            )
                        }
                    }
                }
            }
            if (tape) {
                Box(
                    Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = -(width * TAPE_HEIGHT_RATIO) / 2)
                        .size(width * TAPE_WIDTH_RATIO, width * TAPE_HEIGHT_RATIO)
                        .tilt(TAPE_TILT)
                        .background(colors.tape),
                )
            }
        }
    }
}

@Preview
@Composable
private fun PolaroidPreview() {
    CampusTheme {
        Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Polaroid(null, Modifier.width(214.dp).tilt(-2.5f), caption = "Belang")
            Polaroid(null, Modifier.width(214.dp), developing = true)
            Polaroid(null, Modifier.width(110.dp), caption = "24 Nov", captionEnd = "Raden Wijaya", tape = false)
        }
    }
}
