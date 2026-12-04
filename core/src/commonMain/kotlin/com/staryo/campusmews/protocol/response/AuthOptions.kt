package com.staryo.campusmews.protocol.response

import com.staryo.campusmews.model.player.Player
import kotlinx.serialization.Serializable

@Serializable
data class AuthOptions(
    // local mode: sign-in is mocked, so you pick who to be
    val mock: Boolean,
    // the seeded player you can be; null when it isn't there
    val samplePlayer: Player?,
    // public OAuth client ids; null when that provider isn't set up
    val googleClientId: String? = null,
    val githubClientId: String? = null,
    // the desktop app asks Google as its own client
    val googleDesktopClientId: String? = null,
    // where the providers send the browser back: <publicUrl>/auth/<provider>/callback
    val publicUrl: String? = null,
)
