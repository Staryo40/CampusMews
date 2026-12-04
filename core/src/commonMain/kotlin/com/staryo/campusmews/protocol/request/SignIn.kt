package com.staryo.campusmews.protocol.request

import kotlinx.serialization.Serializable

@Serializable
data class SignIn(
    val credential: String,
    val kind: CredentialKind = CredentialKind.ID_TOKEN,
    // a code that came back to the desktop app's own address on 127.0.0.1, with its PKCE verifier
    val redirectUri: String? = null,
    val codeVerifier: String? = null,
)
