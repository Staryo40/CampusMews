package com.staryo.campusmews.protocol.error

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val code: ErrorCode,
)
