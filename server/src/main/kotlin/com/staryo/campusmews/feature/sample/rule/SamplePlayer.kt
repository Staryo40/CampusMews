package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class SamplePlayer(
    val key: String,
    val account: String,
    val username: String,
)
