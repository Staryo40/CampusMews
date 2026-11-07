package com.staryo.catgo.protocol.error

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val code: ErrorCode,
)
