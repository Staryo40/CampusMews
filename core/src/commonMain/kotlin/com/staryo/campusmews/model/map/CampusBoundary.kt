package com.staryo.campusmews.model.map

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.Serializable

@Serializable
data class CampusBoundary(val shape: List<GeoLocation>) {
    companion object {
        // TODO: replace dummy rectangle with real campus polygon
        val Default = CampusBoundary(
            listOf(
                GeoLocation(-6.8870, 107.6075),
                GeoLocation(-6.8870, 107.6135),
                GeoLocation(-6.8945, 107.6135),
                GeoLocation(-6.8945, 107.6075),
            )
        )
    }
}
