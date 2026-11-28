package com.staryo.campusmews.model.common

import kotlinx.serialization.Serializable

@Serializable
data class GeoLocation(
    val lat: Double, 
    val lon: Double,
)
