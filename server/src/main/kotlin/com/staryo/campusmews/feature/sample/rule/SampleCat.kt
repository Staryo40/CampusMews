package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class SampleCat(
    val key: String,
    val name: String?,
)
