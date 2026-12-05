package com.staryo.campusmews.feature.seed.rule

import kotlinx.serialization.Serializable

// path is relative to the Data folder; takenAt is ISO 8601 with its offset
@Serializable
data class SeedPhoto(
    val path: String,
    val cat: Int,
    val lat: Double,
    val lon: Double,
    val takenAt: String,
)
