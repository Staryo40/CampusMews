package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class SampleDetection(
    val cat: String,
    val box: List<Int>,
    val state: String,
    val firstGuess: SampleGuess? = null,
)
