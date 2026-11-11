package com.staryo.catgo.protocol.request

import kotlinx.serialization.Serializable

@Serializable
data class CompleteSignup(
    val signupToken: String,
    val username: String,
)
