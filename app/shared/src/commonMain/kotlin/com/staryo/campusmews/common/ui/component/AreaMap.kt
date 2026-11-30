package com.staryo.campusmews.common.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.map_area
import com.staryo.campusmews.common.ui.map.BaseMap
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.compose.resources.painterResource
import kotlin.math.max
import kotlin.math.min

// room round the dots, in metres
private const val MARGIN_METRES = 60f
// the map never zooms in past this, so a cat seen in one spot still shows its surroundings
private const val MAX_DP_PER_METRE = 1.4f
private const val MIN_DP_PER_METRE = 0.35f

// a piece of the labelled base map framing the given places, each marked with a terra dot
@Composable
fun AreaMap(
    points: List<GeoLocation>,
    modifier: Modifier = Modifier,
    dot: Color = CampusTheme.colors.terra,
) {
    val colors = CampusTheme.colors
    val map = painterResource(Res.drawable.map_area)
    val spots = points.map { BaseMap.fractionOf(it).let { f -> Offset(f.x * BaseMap.AREA_WIDTH_DP, f.y * BaseMap.AREA_HEIGHT_DP) } }
    
    BoxWithConstraints(modifier.clipToBounds()) {
        val width = maxWidth.value
        val height = maxHeight.value
        val left = spots.minOfOrNull { it.x } ?: (BaseMap.AREA_WIDTH_DP / 2)
        val right = spots.maxOfOrNull { it.x } ?: left
        val top = spots.minOfOrNull { it.y } ?: (BaseMap.AREA_HEIGHT_DP / 2)
        val bottom = spots.maxOfOrNull { it.y } ?: top
        val margin = MARGIN_METRES * BaseMap.AREA_DP_PER_METRE
        val fit = min(width / (right - left + 2 * margin), height / (bottom - top + 2 * margin))
        val scale = fit.coerceIn(MIN_DP_PER_METRE, MAX_DP_PER_METRE) / BaseMap.AREA_DP_PER_METRE
        val shift = Offset(width / 2 - (left + right) / 2 * scale, height / 2 - (top + bottom) / 2 * scale)
        
        Canvas(Modifier.fillMaxSize()) {
            drawRect(colors.mapGround)
            translate(shift.x.dp.toPx(), shift.y.dp.toPx()) {
                with(map) { draw(Size(BaseMap.AREA_WIDTH_DP * scale * density, BaseMap.AREA_HEIGHT_DP * scale * density)) }
            }
            spots.forEach { spot ->
                val centre = Offset((spot.x * scale + shift.x).dp.toPx(), (spot.y * scale + shift.y).dp.toPx())
                drawCircle(colors.card, 7.dp.toPx(), centre)
                drawCircle(dot, max(5.dp.toPx(), 1f), centre)
            }
        }
    }
}
