package com.staryo.campusmews.model.player

import kotlinx.serialization.Serializable

// you, as only you see yourself: the logins your account uses ("google", "github", "mock")
@Serializable
data class Me(
    val player: Player,
    val providers: List<String>,
)
