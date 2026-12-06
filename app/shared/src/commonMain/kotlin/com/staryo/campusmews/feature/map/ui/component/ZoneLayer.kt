@file:Suppress("ktlint:compose:multiple-emitters-check")

package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.staryo.campusmews.common.ui.map.BaseMap
import com.staryo.campusmews.common.ui.map.MapProjection
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.model.map.Zone
import kotlin.uuid.Uuid

private const val TINT_ALPHA = 0.42f
private const val LIFTED_ALPHA = 0.75f

// the other zones while one is lifted
private const val SOFTENED_ALPHA = 0.35f

private class ZoneShape(
    val zone: Zone,
    val metres: List<Offset>,
) {
    val middle = Offset(metres.sumOf { it.x.toDouble() }.toFloat() / metres.size, metres.sumOf { it.y.toDouble() }.toFloat() / metres.size)
}

// each zone a light tint edged in its own darker ink, neighbours never sharing one; a tapped zone lifts, the rest soften
@Composable
fun ZoneLayer(
    zones: List<Zone>,
    tints: Map<Uuid, Int>,
    projection: MapProjection,
    showNames: Boolean,
    modifier: Modifier = Modifier,
    lifted: Uuid? = null,
) {
    val colors = CampusTheme.colors
    val shapes = remember(zones) { zones.filter { it.shape.size >= 3 }.map { zone -> ZoneShape(zone, zone.shape.map(BaseMap::metresOf)) } }

    Canvas(modifier.fillMaxSize()) {
        shapes.sortedBy { it.zone.id == lifted }.forEach { shape ->
            val index = tints[shape.zone.id] ?: 0
            val tint = colors.zoneTints[index % colors.zoneTints.size]
            val ink = colors.zoneInks[index % colors.zoneInks.size]
            val isLifted = shape.zone.id == lifted
            val alpha =
                when {
                    lifted == null -> 1f
                    isLifted -> 1f
                    else -> SOFTENED_ALPHA
                }
            val path =
                Path().apply {
                    shape.metres.forEachIndexed { i, metres ->
                        val point = projection.toScreen(metres) * density
                        if (i == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
                    }
                    close()
                }
            drawPath(path, tint, alpha = (if (isLifted) LIFTED_ALPHA else TINT_ALPHA) * alpha)
            drawPath(path, ink, alpha = alpha, style = Stroke((if (isLifted) 3.dp else 1.8.dp).toPx(), join = StrokeJoin.Round))
        }
    }
    if (!showNames) return
    val style = CampusTheme.type.label.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, shadow = Shadow(colors.paper, blurRadius = 6f))
    for (shape in shapes) {
        Text(
            shape.zone.name,
            style = style,
            color = colors.ink.copy(alpha = if (lifted == null || lifted == shape.zone.id) 1f else SOFTENED_ALPHA),
            maxLines = 1,
            modifier = Modifier.placeAt({ projection.toScreen(shape.middle) }),
        )
    }
}
