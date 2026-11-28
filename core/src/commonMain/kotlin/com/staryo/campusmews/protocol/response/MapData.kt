package com.staryo.campusmews.protocol.response

import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.Zone
import kotlinx.serialization.Serializable

@Serializable
data class MapData(
    val boundary: CampusBoundary,
    val zones: List<Zone>,
)
