package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class SampleGuess(
    val cat: String,
    val state: String,
)
