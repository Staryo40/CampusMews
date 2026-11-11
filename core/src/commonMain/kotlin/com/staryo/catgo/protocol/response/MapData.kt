package com.staryo.catgo.protocol.response

import com.staryo.catgo.model.map.CampusBoundary
import com.staryo.catgo.model.map.Zone
import kotlinx.serialization.Serializable

@Serializable
data class MapData(
    val boundary: CampusBoundary,
    val zones: List<Zone>,
)
