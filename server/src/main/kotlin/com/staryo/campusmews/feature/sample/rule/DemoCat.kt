package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class DemoCat(
    val cat: String,
    val box: List<Int>,
    val looksLike: DemoLookalike? = null,
)
