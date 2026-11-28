package com.staryo.campusmews.protocol.response

import com.staryo.campusmews.model.player.Player
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface SignInResponse {
    @Serializable
    @SerialName("signedIn")
    data class SignedIn(
        val accessToken: String,
        val player: Player,
    ) : SignInResponse

    @Serializable
    @SerialName("needsUsername")
    data class NeedsUsername(
        val signupToken: String,
    ) : SignInResponse
}
