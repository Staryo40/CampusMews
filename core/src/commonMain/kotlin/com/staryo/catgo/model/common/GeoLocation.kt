package com.staryo.catgo.model.common

import kotlinx.serialization.Serializable

@Serializable
data class GeoLocation(
    val lat: Double, 
    val lon: Double,
)
