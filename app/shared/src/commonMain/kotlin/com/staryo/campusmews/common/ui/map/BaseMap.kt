package com.staryo.campusmews.common.ui.map

import androidx.compose.ui.geometry.Offset
import com.staryo.campusmews.model.common.GeoLocation

// the pre-rendered base map's geo bounds, as printed by Design/style/map_slices/render.py
private const val NORTH = -6.882287
private const val SOUTH = -6.898713
private const val WEST = 107.603285
private const val EAST = 107.617715

// map_near.png at 0.5 dp per metre, map_area.png at 1 dp per metre, and the Map tab's tiles; all cover the same ground
object BaseMap {
    const val NEAR_WIDTH_DP = 797f
    const val NEAR_HEIGHT_DP = 908f
    const val NEAR_DP_PER_METRE = 0.5f
    const val AREA_WIDTH_DP = 1595f
    const val AREA_HEIGHT_DP = 1816f
    const val AREA_DP_PER_METRE = 1f

    // the ground every map image covers, in metres
    const val WIDTH_METRES = AREA_WIDTH_DP / AREA_DP_PER_METRE
    const val HEIGHT_METRES = AREA_HEIGHT_DP / AREA_DP_PER_METRE

    // where a place falls on the map, in metres from its top left
    fun metresOf(location: GeoLocation): Offset = fractionOf(location).let { Offset(it.x * WIDTH_METRES, it.y * HEIGHT_METRES) }

    // the place at a point on the map, in metres from its top left
    fun locationOf(metres: Offset): GeoLocation =
        GeoLocation(
            NORTH - metres.y / HEIGHT_METRES * (NORTH - SOUTH),
            WEST + metres.x / WIDTH_METRES * (EAST - WEST),
        )

    // where a place falls on the map, as a share of its width and height (0..1)
    fun fractionOf(location: GeoLocation): Offset =
        Offset(
            ((location.lon - WEST) / (EAST - WEST)).toFloat(),
            ((NORTH - location.lat) / (NORTH - SOUTH)).toFloat(),
        )
}
