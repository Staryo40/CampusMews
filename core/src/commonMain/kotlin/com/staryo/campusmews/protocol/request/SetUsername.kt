package com.staryo.campusmews.protocol.request

import kotlinx.serialization.Serializable

@Serializable
data class SetUsername(
    val username: String,
)
