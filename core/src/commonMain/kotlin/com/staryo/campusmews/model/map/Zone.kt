package com.staryo.campusmews.model.map

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class Zone(
    val id: Uuid, 
    val name: String, 
    val shape: List<GeoLocation>,
    val band: Int?,
)
