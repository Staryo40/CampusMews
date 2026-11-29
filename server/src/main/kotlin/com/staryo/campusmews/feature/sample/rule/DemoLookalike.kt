package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class DemoLookalike(
    val cat: String,
    val similarity: Double,
)
