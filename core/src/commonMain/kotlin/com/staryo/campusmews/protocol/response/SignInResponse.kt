package com.staryo.campusmews.protocol.response

import com.staryo.campusmews.model.player.Me
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
sealed interface SignInResponse {
    @Serializable
    @SerialName("signedIn")
    data class SignedIn(
        val accessToken: String,
        val me: Me,
    ) : SignInResponse

    @Serializable
    @SerialName("needsUsername")
    data class NeedsUsername(
        val signupToken: String,
        // the id the new player will have, so its generated picture already shows
        val playerId: Uuid,
    ) : SignInResponse
}
