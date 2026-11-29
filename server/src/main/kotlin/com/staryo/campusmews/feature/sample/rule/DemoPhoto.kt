package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class DemoPhoto(
    val sha256: String,
    val cats: List<DemoCat>,
)
