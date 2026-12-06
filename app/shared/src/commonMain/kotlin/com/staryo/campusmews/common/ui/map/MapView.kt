package com.staryo.campusmews.common.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.map_attribution
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt

// a wheel notch zooms by this much
private const val WHEEL_ZOOM = 1.15f

// where things sit on the map view: a place's screen position in dp from the view's top left
class MapProjection(
    private val camera: MapCamera,
    private val widthDp: Float,
    private val heightDp: Float,
) {
    fun toScreen(location: GeoLocation): Offset = toScreen(BaseMap.metresOf(location))

    fun toScreen(metres: Offset): Offset = (metres - camera.centre) * camera.scale + Offset(widthDp / 2, heightDp / 2)

    fun toMetres(screen: Offset): Offset = (screen - Offset(widthDp / 2, heightDp / 2)) / camera.scale + camera.centre
}

// the levelled campus map (bare: without its labels): pan, pinch, double tap and wheel to zoom; overlays (pins, dots) are drawn by the caller
@Composable
fun MapView(
    camera: MapCamera,
    modifier: Modifier = Modifier,
    bare: Boolean = false,
    onTap: (screen: Offset, projection: MapProjection) -> Unit = { _, _ -> },
    overlay: @Composable BoxScope.(MapProjection) -> Unit = {},
) {
    val colors = CampusTheme.colors
    val cache = rememberTileCache(bare)
    val scope = rememberCoroutineScope()

    BoxWithConstraints(modifier.clipToBounds().background(colors.mapGround)) {
        val widthDp = maxWidth.value
        val heightDp = maxHeight.value
        val level by remember(camera) { derivedStateOf { MapLevels.forScale(camera.scale) } }
        val visible by remember(camera, bare, widthDp, heightDp) {
            derivedStateOf { visibleTiles(MapLevels.forScale(camera.scale), bare, camera, widthDp, heightDp) }
        }
        val projection = remember(camera, widthDp, heightDp) { MapProjection(camera, widthDp, heightDp) }

        // the gesture blocks outlive recompositions, so they read the latest of these
        val latestTap by rememberUpdatedState(onTap)
        val latestProjection by rememberUpdatedState(projection)

        LaunchedEffect(visible) { cache.load(visible) }
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(camera, widthDp, heightDp) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        camera.transform(centroid.toDp(this) - Offset(widthDp / 2, heightDp / 2), zoom, pan.toDp(this))
                    }
                }.pointerInput(camera, widthDp, heightDp) {
                    detectTapGestures(
                        onTap = { latestTap(it.toDp(this), latestProjection) },
                        onDoubleTap = { at ->
                            val focus = at.toDp(this) - Offset(widthDp / 2, heightDp / 2)
                            scope.launch { camera.animateTo(camera.centre + focus / camera.scale, camera.scale * 2) }
                        },
                    )
                }.pointerInput(camera, widthDp, heightDp) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type != PointerEventType.Scroll) continue
                            val change = event.changes.first()
                            val focus = change.position.toDp(this) - Offset(widthDp / 2, heightDp / 2)
                            camera.transform(focus, WHEEL_ZOOM.pow(-change.scrollDelta.y), Offset.Zero)
                            change.consume()
                        }
                    }
                },
        ) {
            drawLevel(MapLevels.Far, allTiles(MapLevels.Far, bare), cache, camera, widthDp, heightDp)
            if (level != MapLevels.Far) drawLevel(level, visible, cache, camera, widthDp, heightDp)
        }
        overlay(projection)
        Text(
            stringResource(Res.string.map_attribution),
            style = CampusTheme.type.label.copy(fontSize = 9.5.sp),
            color = colors.soft,
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .background(colors.card.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
        )
    }
}

private fun Offset.toDp(density: Density): Offset = this / density.density

// the tiles under the view, plus one ring round it so panning finds them ready
private fun visibleTiles(
    level: MapLevel,
    bare: Boolean,
    camera: MapCamera,
    widthDp: Float,
    heightDp: Float,
): List<TileKey> {
    val halfW = widthDp / 2 / camera.scale
    val halfH = heightDp / 2 / camera.scale
    val first = { metres: Float -> floor(metres / level.tileMetres).toInt() - 1 }
    val last = { metres: Float -> ceil(metres / level.tileMetres).toInt() }
    val columns = first(camera.centre.x - halfW).coerceAtLeast(0)..last(camera.centre.x + halfW).coerceAtMost(level.columns - 1)
    val rows = first(camera.centre.y - halfH).coerceAtLeast(0)..last(camera.centre.y + halfH).coerceAtMost(level.rows - 1)

    return rows.flatMap { row -> columns.map { TileKey(level.folder(bare), row, it) } }
}

// each tile's edges are rounded from the same metre lines its neighbours use, so no seams open between them
private fun DrawScope.drawLevel(
    level: MapLevel,
    keys: List<TileKey>,
    cache: TileCache,
    camera: MapCamera,
    widthDp: Float,
    heightDp: Float,
) {
    val toPx = { metresX: Float, metresY: Float ->
        Offset(
            ((metresX - camera.centre.x) * camera.scale + widthDp / 2) * density,
            ((metresY - camera.centre.y) * camera.scale + heightDp / 2) * density,
        )
    }
    for (key in keys) {
        val image = cache[key] ?: continue
        val metresPerPixel = 1f / (level.density * level.dpPerMetre)
        val left = key.column * level.tileMetres
        val top = key.row * level.tileMetres
        val topLeft = toPx(left, top)
        val bottomRight = toPx(left + image.width * metresPerPixel, top + image.height * metresPerPixel)
        val x = topLeft.x.roundToInt()
        val y = topLeft.y.roundToInt()
        drawImage(image, dstOffset = IntOffset(x, y), dstSize = IntSize(bottomRight.x.roundToInt() - x, bottomRight.y.roundToInt() - y))
    }
}
