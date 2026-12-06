package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.staryo.campusmews.common.ui.modifier.hardShadow
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.modifier.tilt
import com.staryo.campusmews.common.ui.theme.CampusTheme

private val StickerShape = RoundedCornerShape(14.dp)
private val PhotoShape = RoundedCornerShape(10.dp)
private val ClusterShape = RoundedCornerShape(13.dp)
private val StickerSide = 46.dp
private val PinWidth = 64.dp
private const val CLUSTER_TILT = 4f
private const val PICKED_TILT = -5f
private const val PICKED_SCALE = 1.12f
internal val NotMetFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.15f) })

// the pin's ink dot sits this far below its top; the dot is the cat's spot
val PinDotFromTop = 58.5.dp

// the sticker's middle, above the spot: where a pin or a cluster is tapped
val PinTapLift = 35.5.dp

// a cat's sticker on a tail, an ink dot on its spot, the name under it; not met is dashed and greyed (never for guests);
// the picked one grows, tilts and gets a hard shadow
@Composable
fun CatPin(
    name: String,
    photo: Painter?,
    tint: Color,
    met: Boolean,
    modifier: Modifier = Modifier,
    picked: Boolean = false,
) {
    val colors = CampusTheme.colors
    val fill = if (met) tint else colors.card

    Column(modifier.width(PinWidth), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(StickerSide)
                .then(
                    if (picked) {
                        Modifier.tilt(PICKED_TILT).scale(PICKED_SCALE).hardShadow(StickerShape, colors.ink, 2.5.dp)
                    } else if (met) {
                        Modifier.paperShadow(StickerShape)
                    } else {
                        Modifier
                    },
                ).drawBehind {
                    val stroke = 1.8.dp.toPx()
                    val effect = if (met) null else PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.5.dp.toPx()))
                    val tail =
                        Path().apply {
                            moveTo(size.width / 2 - 6.5.dp.toPx(), size.height - stroke)
                            lineTo(size.width / 2, size.height + 7.dp.toPx())
                            lineTo(size.width / 2 + 6.5.dp.toPx(), size.height - stroke)
                            close()
                        }
                    drawPath(tail, fill)
                    drawRoundRect(fill, cornerRadius = CornerRadius(14.dp.toPx()))
                    drawRoundRect(colors.ink, cornerRadius = CornerRadius(14.dp.toPx()), style = Stroke(stroke, pathEffect = effect))
                    val sides =
                        Path().apply {
                            moveTo(size.width / 2 - 6.5.dp.toPx(), size.height)
                            lineTo(size.width / 2, size.height + 7.dp.toPx())
                            lineTo(size.width / 2 + 6.5.dp.toPx(), size.height)
                        }
                    drawPath(sides, colors.ink, style = Stroke(stroke, pathEffect = effect))
                    // the tail's mouth, so the sticker's edge doesn't cut across it
                    drawLine(
                        fill,
                        Offset(size.width / 2 - 5.dp.toPx(), size.height - stroke / 2),
                        Offset(
                            size.width / 2 + 5.dp.toPx(),
                            size.height - stroke / 2,
                        ),
                        stroke * 1.2f,
                    )
                }.padding(4.dp),
        ) {
            Image(
                photo ?: ColorPainter(colors.line),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = if (met) null else NotMetFilter,
                alpha = if (met) 1f else 0.85f,
                modifier = Modifier.fillMaxSize().clip(PhotoShape),
            )
        }
        Box(
            Modifier
                .padding(top = 7.dp)
                .size(11.dp)
                .background(colors.paper, CircleShape)
                .padding(2.dp)
                .background(colors.ink, CircleShape),
        )
        Text(
            name,
            style = CampusTheme.type.headLabel.copy(shadow = Shadow(colors.paper, blurRadius = 6f)),
            color = colors.ink,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 1.dp),
        )
    }
}

// several cats too close to tell apart at this zoom: a sun sticker with how many
@Composable
fun ClusterBadge(
    count: Int,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    Box(
        modifier
            .size(44.dp)
            .tilt(CLUSTER_TILT)
            .paperShadow(ClusterShape)
            .background(colors.sunSticker, ClusterShape)
            .border(CampusTheme.shapes.outline, colors.ink, ClusterShape),
        contentAlignment = Alignment.Center,
    ) {
        Text("+$count", style = CampusTheme.type.bodyStrong.copy(fontSize = 15.sp), color = colors.ink)
    }
}

// a pin moved off its spot so it can be tapped: a thin line back to a small dot where the cat really is
@Composable
fun LeaderLines(
    lines: () -> List<Pair<Offset, Offset>>,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    Canvas(modifier.fillMaxSize()) {
        lines().forEach { (from, to) ->
            drawLine(colors.soft, from * density, to * density, 1.4.dp.toPx())
            drawCircle(colors.ink, 3.dp.toPx(), to * density)
        }
    }
}

@Preview
@Composable
private fun CatPinPreview() {
    CampusTheme {
        Box(Modifier.background(CampusTheme.colors.mapGround).padding(16.dp)) {
            Row {
                CatPin("Gary", null, CampusTheme.colors.catTints[1], met = true)
                CatPin("Cream cat", null, CampusTheme.colors.catTints[0], met = false)
                ClusterBadge(4, Modifier.padding(start = 12.dp, top = 12.dp))
            }
        }
    }
}
