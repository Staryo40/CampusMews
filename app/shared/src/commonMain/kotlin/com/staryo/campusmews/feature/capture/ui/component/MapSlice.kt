package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.map_inside
import campusmews.app.shared.generated.resources.map_near
import campusmews.app.shared.generated.resources.map_town
import campusmews.app.shared.generated.resources.slice_campus
import campusmews.app.shared.generated.resources.slice_distance
import campusmews.app.shared.generated.resources.slice_this_way
import com.staryo.campusmews.common.ui.map.BaseMap
import com.staryo.campusmews.common.ui.modifier.paperShadow
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusEntrance
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private val SliceSize = 260.dp
private const val SLICE_HALF = 130f

// the slice shows at least 520 m across, more when you're further out so both ends fit
private const val NEAR_MIN_METRES = 520.0
private const val NEAR_PADDING_METRES = 220.0

private const val RIM_RADIUS = 112f

// a round slice of the base map, as the camera blocked pages show it
@Composable
private fun MapSlice(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = CampusTheme.colors

    Box(
        modifier
            .size(SliceSize)
            .paperShadow(CircleShape)
            .clip(CircleShape)
            .background(colors.mapGround)
            .border(2.dp, colors.ink, CircleShape),
        content = content,
    )
}

// inside campus with no position: a "?" where you'd be, or a soft pulsing dot while the location is found
@Composable
fun InsideSlice(
    finding: Boolean,
    modifier: Modifier = Modifier,
) {
    MapSlice(modifier) {
        Image(
            painterResource(Res.drawable.map_inside),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (finding) PulsingDot(Modifier.align(Alignment.Center)) else UnknownSpot(Modifier.align(Alignment.Center))
    }
}

// the campus small in the middle; with a bearing, your dot on the rim in that direction
@Composable
fun TownSlice(
    bearingDegrees: Double?,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors

    MapSlice(modifier) {
        Image(
            painterResource(Res.drawable.map_town),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        bearingDegrees?.let { bearing ->
            val angle = bearing * PI / 180
            val dot = Offset(SLICE_HALF + RIM_RADIUS * sin(angle).toFloat(), SLICE_HALF - RIM_RADIUS * cos(angle).toFloat())
            Canvas(Modifier.fillMaxSize()) { drawWayOut(angle, colors.blue) }
            YouDot(dot, haloAlpha = 0.22f, haloRadius = 19.dp, dotRadius = 9.dp)
            ThisWayNote(dot)
        }
        MapTag(stringResource(Res.string.slice_campus), Modifier.align(Alignment.Center), campus = true)
    }
}

// you, the closest entrance and the dashed way in between, with the distance
@Composable
fun NearSlice(
    you: GeoLocation,
    entrance: CampusEntrance,
    distanceM: Double,
    modifier: Modifier = Modifier,
) {
    val colors = CampusTheme.colors
    val map = painterResource(Res.drawable.map_near)
    val scale = (SliceSize.value / max(NEAR_MIN_METRES, distanceM + NEAR_PADDING_METRES) / BaseMap.NEAR_DP_PER_METRE).toFloat()
    val youAt = nearPoint(you)
    val gateAt = nearPoint(entrance.location)
    val centre = Offset((youAt.x + gateAt.x) / 2, (youAt.y + gateAt.y) / 2)
    val shift = Offset(SLICE_HALF, SLICE_HALF) - centre * scale
    val youDot = youAt * scale + shift
    val gate = gateAt * scale + shift

    MapSlice(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            translate(shift.x.dp.toPx(), shift.y.dp.toPx()) {
                with(map) { draw(Size(BaseMap.NEAR_WIDTH_DP * scale * density, BaseMap.NEAR_HEIGHT_DP * scale * density)) }
            }
            drawLine(
                colors.blue,
                youDot.toPx(this),
                gate.toPx(this),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
            )
            drawGate(gate.toPx(this), colors.card, colors.ink)
        }
        YouDot(youDot, haloAlpha = 0.18f, haloRadius = 18.dp, dotRadius = 8.dp)
        Placed(gate, alignEnd = gate.x > SLICE_HALF, gap = 12.dp) { MapTag(entrance.name) }
        DistanceNote(
            stringResource(Res.string.slice_distance, roundedMetres(distanceM)),
            Offset((youDot.x + gate.x) / 2 + 10, (youDot.y + gate.y) / 2 - 10),
        )
    }
}

fun roundedMetres(distanceM: Double): Int = (distanceM / 10).roundToInt() * 10

private fun nearPoint(location: GeoLocation): Offset =
    BaseMap.fractionOf(location).let {
        Offset(
            it.x * BaseMap.NEAR_WIDTH_DP,
            it.y * BaseMap.NEAR_HEIGHT_DP,
        )
    }

private fun Offset.toPx(scope: DrawScope): Offset = with(scope) { Offset(x.dp.toPx(), y.dp.toPx()) }

private fun DrawScope.drawGate(
    at: Offset,
    fill: Color,
    ink: Color,
) {
    val side = 14.dp.toPx()
    val corner = CornerRadius(4.dp.toPx())
    rotate(45f, pivot = at) {
        val topLeft = Offset(at.x - side / 2, at.y - side / 2)
        drawRoundRect(fill, topLeft, Size(side, side), corner)
        drawRoundRect(ink, topLeft, Size(side, side), corner, style = Stroke(2.dp.toPx()))
    }
}

// a short dashed way from the campus toward your dot
private fun DrawScope.drawWayOut(
    angle: Double,
    color: Color,
) {
    fun at(
        radius: Float,
        sideways: Float = 0f,
    ) = Offset(
        (SLICE_HALF + radius * sin(angle) + sideways * cos(angle)).toFloat(),
        (SLICE_HALF - radius * cos(angle) + sideways * sin(angle)).toFloat(),
    ).toPx(this)
    val start = at(66f)
    val bend = at(86f, 4f)
    val end = at(102f)
    val path =
        Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(bend.x, bend.y, end.x, end.y)
        }

    drawPath(
        path,
        color,
        style =
            Stroke(
                3.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 6.dp.toPx())),
            ),
    )
}

@Composable
private fun YouDot(
    at: Offset,
    haloAlpha: Float,
    haloRadius: Dp,
    dotRadius: Dp,
) {
    val blue = CampusTheme.colors.blue

    Canvas(Modifier.fillMaxSize()) {
        val centre = at.toPx(this)
        drawCircle(blue.copy(alpha = haloAlpha), haloRadius.toPx(), centre)
        drawCircle(Color.White, (dotRadius + 3.dp).toPx(), centre)
        drawCircle(blue, dotRadius.toPx(), centre)
    }
}

@Composable
private fun PulsingDot(modifier: Modifier = Modifier) {
    val blue = CampusTheme.colors.blue
    val breathe =
        if (CampusTheme.reducedMotion) {
            1f
        } else {
            val transition = rememberInfiniteTransition()
            val value by transition.animateFloat(
                0.8f,
                1f,
                infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            )
            value
        }

    Canvas(modifier.size(80.dp)) {
        drawCircle(blue.copy(alpha = 0.08f), 40.dp.toPx() * breathe)
        drawCircle(blue.copy(alpha = 0.18f), 22.dp.toPx() * breathe)
        drawCircle(Color.White, 11.dp.toPx())
        drawCircle(blue, 8.dp.toPx())
    }
}

@Composable
private fun UnknownSpot(modifier: Modifier = Modifier) {
    val blue = CampusTheme.colors.blue

    Box(modifier.size(50.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 2.5.dp.toPx()
            drawCircle(blue.copy(alpha = 0.12f))
            drawCircle(
                blue,
                radius = size.minDimension / 2 - stroke / 2,
                style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
            )
        }
        Text("?", style = CampusTheme.type.body.copy(fontSize = 20.sp, fontWeight = FontWeight.Black), color = blue)
    }
}

@Composable
private fun MapTag(
    text: String,
    modifier: Modifier = Modifier,
    campus: Boolean = false,
) {
    val colors = CampusTheme.colors
    val shape = RoundedCornerShape(if (campus) 8.dp else 6.dp)
    val style =
        if (campus) {
            CampusTheme.type.headLabel.copy(fontSize = 15.sp)
        } else {
            CampusTheme.type.label.copy(fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
        }

    Text(
        text,
        style = style,
        color = colors.ink,
        maxLines = 1,
        modifier =
            modifier
                .background(colors.card.copy(alpha = if (campus) 0.92f else 0.9f), shape)
                .then(if (campus) Modifier.border(1.6.dp, colors.ink, shape) else Modifier)
                .padding(horizontal = if (campus) 8.dp else 6.dp, vertical = 1.dp),
    )
}

@Composable
private fun DistanceNote(
    text: String,
    at: Offset,
) {
    val colors = CampusTheme.colors

    Placed(at, alignEnd = false, gap = 0.dp, centred = true) {
        Text(
            text,
            style = CampusTheme.type.handSmall,
            color = colors.blue,
            modifier =
                Modifier
                    .background(colors.card.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp),
        )
    }
}

@Composable
private fun ThisWayNote(dot: Offset) {
    val left = dot.x > SLICE_HALF

    Placed(Offset(dot.x, dot.y - 8), alignEnd = left, gap = 20.dp) {
        Text(
            stringResource(Res.string.slice_this_way),
            style = CampusTheme.type.handSmall.copy(lineHeight = 15.75.sp),
            color = CampusTheme.colors.blue,
            textAlign = if (left) TextAlign.End else TextAlign.Start,
        )
    }
}

// places its content beside a point of the slice: after it, before it (alignEnd), or centred on it; vertically centred
@Composable
private fun Placed(
    at: Offset,
    alignEnd: Boolean,
    gap: Dp,
    centred: Boolean = false,
    content: @Composable () -> Unit,
) {
    Layout(content, Modifier.fillMaxSize()) { measurables, constraints ->
        val placeable = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
        val x = at.x.dp.roundToPx()
        val y = at.y.dp.roundToPx() - placeable.height / 2
        val left =
            when {
                centred -> x - placeable.width / 2
                alignEnd -> x - gap.roundToPx() - placeable.width
                else -> x + gap.roundToPx()
            }
        layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(IntOffset(left, y)) }
    }
}
