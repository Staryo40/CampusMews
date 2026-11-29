package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class SamplePhoto(
    val file: String,
    val player: String,
    val daysAgo: Int,
    val lat: Double,
    val lon: Double,
    val cats: List<SampleDetection>,
)
