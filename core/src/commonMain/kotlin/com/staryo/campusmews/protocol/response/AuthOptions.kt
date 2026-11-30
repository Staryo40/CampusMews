package com.staryo.campusmews.protocol.response

import com.staryo.campusmews.model.player.Player
import kotlinx.serialization.Serializable

@Serializable
data class AuthOptions(
    // local mode: sign-in is mocked, so you pick who to be
    val mock: Boolean,
    // the seeded player you can be; null when it isn't there
    val samplePlayer: Player?,
)
