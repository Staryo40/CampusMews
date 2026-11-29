package com.staryo.campusmews.model.player

import kotlinx.serialization.Serializable

@Serializable
data class ZoneCount(
    val name: String,
    val photos: Int,
)
