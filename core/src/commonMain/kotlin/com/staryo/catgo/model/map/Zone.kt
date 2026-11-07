package com.staryo.catgo.model.map

import com.staryo.catgo.model.common.GeoLocation
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class Zone(
    val id: Uuid, 
    val name: String, 
    val shape: List<GeoLocation>,
)
