package com.staryo.campusmews.common.ui.map

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.staryo.campusmews.model.common.GeoLocation

const val MIN_DP_PER_METRE = 0.3f
const val MAX_DP_PER_METRE = 2.2f

// where the map looks (its centre, in metres from the map's top left) and how close (dp per metre)
class MapCamera(
    centre: Offset,
    scale: Float,
) {
    var centre by mutableStateOf(centre)
        private set
    var scale by mutableStateOf(scale.coerceIn(MIN_DP_PER_METRE, MAX_DP_PER_METRE))
        private set

    val atMaxZoom: Boolean get() = scale >= MAX_DP_PER_METRE - 0.01f

    // zoom by a factor round a point on screen (dp from the view's centre), then pan by a screen distance (dp)
    fun transform(
        focus: Offset,
        zoom: Float,
        pan: Offset,
    ) {
        val target = (scale * zoom).coerceIn(MIN_DP_PER_METRE, MAX_DP_PER_METRE)
        val under = centre + focus / scale
        centre = clamp(under - focus / target - pan / target)
        scale = target
    }

    fun jumpTo(
        centre: Offset,
        scale: Float = this.scale,
    ) {
        this.centre = clamp(centre)
        this.scale = scale.coerceIn(MIN_DP_PER_METRE, MAX_DP_PER_METRE)
    }

    suspend fun animateTo(
        centre: Offset,
        scale: Float = this.scale,
        millis: Int = 450,
    ) {
        val fromCentre = this.centre
        val fromScale = this.scale
        val toScale = scale.coerceIn(MIN_DP_PER_METRE, MAX_DP_PER_METRE)
        val progress = Animatable(0f)
        progress.animateTo(1f, tween(millis, easing = FastOutSlowInEasing)) {
            jumpTo(fromCentre + (centre - fromCentre) * value, fromScale + (toScale - fromScale) * value)
        }
    }

    suspend fun animateTo(
        location: GeoLocation,
        scale: Float = this.scale,
    ) = animateTo(BaseMap.metresOf(location), scale)

    private fun clamp(point: Offset): Offset =
        Offset(point.x.coerceIn(0f, BaseMap.WIDTH_METRES), point.y.coerceIn(0f, BaseMap.HEIGHT_METRES))
}

// kept across tab switches and configuration changes
@Composable
fun rememberMapCamera(
    centre: GeoLocation,
    scale: Float,
): MapCamera =
    rememberSaveable(saver = CameraSaver) {
        MapCamera(BaseMap.metresOf(centre), scale)
    }

private val CameraSaver =
    listSaver<MapCamera, Float>(
        save = { listOf(it.centre.x, it.centre.y, it.scale) },
        restore = { MapCamera(Offset(it[0], it[1]), it[2]) },
    )
