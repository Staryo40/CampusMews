package com.staryo.campusmews.model.map

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.Serializable

@Serializable
data class CampusBoundary(
    val shape: List<GeoLocation>,
) {
    companion object {
        // ITB Ganesha's outline, from the hand-drawn zones (v13)
        val Default =
            CampusBoundary(
                listOf(
                    GeoLocation(-6.887851, 107.607955),
                    GeoLocation(-6.887427, 107.608426),
                    GeoLocation(-6.887388, 107.610303),
                    GeoLocation(-6.886987, 107.611300),
                    GeoLocation(-6.887010, 107.613787),
                    GeoLocation(-6.888932, 107.613656),
                    GeoLocation(-6.890661, 107.613463),
                    GeoLocation(-6.891912, 107.613324),
                    GeoLocation(-6.892947, 107.613246),
                    GeoLocation(-6.893881, 107.613208),
                    GeoLocation(-6.893672, 107.611972),
                    GeoLocation(-6.893348, 107.611068),
                    GeoLocation(-6.893286, 107.610427),
                    GeoLocation(-6.893456, 107.609392),
                    GeoLocation(-6.893935, 107.608349),
                    GeoLocation(-6.893641, 107.608195),
                    GeoLocation(-6.892893, 107.607940),
                    GeoLocation(-6.892167, 107.607793),
                    GeoLocation(-6.891009, 107.607762),
                    GeoLocation(-6.889310, 107.607847),
                ),
            )
    }
}
