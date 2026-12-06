package com.staryo.campusmews.feature.map.ui.component

import androidx.compose.ui.geometry.Offset
import com.staryo.campusmews.common.ui.map.BaseMap
import com.staryo.campusmews.common.ui.map.MAX_DP_PER_METRE
import com.staryo.campusmews.common.ui.map.MapCamera
import com.staryo.campusmews.model.common.GeoLocation

private const val SIDE_DP = 32f
private const val SINGLE_POINT_SCALE = 1.5f

// frames the places in a view (dp) between what covers its top and its bottom
internal fun MapCamera.fit(
    places: List<GeoLocation>,
    width: Float,
    height: Float,
    topDp: Float,
    bottomDp: Float,
) {
    val points = places.map(BaseMap::metresOf)
    val left = points.minOf { it.x }
    val right = points.maxOf { it.x }
    val top = points.minOf { it.y }
    val bottom = points.maxOf { it.y }
    val spanX = right - left
    val spanY = bottom - top
    val scale =
        if (spanX < 1f && spanY < 1f) {
            SINGLE_POINT_SCALE
        } else {
            minOf(
                (width - 2 * SIDE_DP) / spanX.coerceAtLeast(1f),
                (height - topDp - bottomDp) / spanY.coerceAtLeast(1f),
            ).coerceAtMost(MAX_DP_PER_METRE)
        }
    // shift so they sit centred in the room left
    val middle = Offset((left + right) / 2, (top + bottom) / 2 - (topDp - bottomDp) / 2 / scale)
    jumpTo(middle, scale)
}
