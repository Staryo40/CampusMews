package com.staryo.campusmews.model.player

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class CatCount(
    val catId: Uuid,
    val name: String,
    val count: Int,
)
