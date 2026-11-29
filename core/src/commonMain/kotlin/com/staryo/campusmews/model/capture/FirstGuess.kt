package com.staryo.campusmews.model.capture

import kotlinx.serialization.Serializable

@Serializable
data class FirstGuess(
    val name: String,
    val tier: RevealTier,
)
