package com.staryo.campusmews.model.player

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class Player(
    val id: Uuid, 
    val username: String, 
    val avatarUrl: String?,
)
