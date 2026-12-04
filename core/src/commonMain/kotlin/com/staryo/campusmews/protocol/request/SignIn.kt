package com.staryo.campusmews.protocol.request

import kotlinx.serialization.Serializable

@Serializable
data class SignIn(
    val credential: String,
    val kind: CredentialKind = CredentialKind.ID_TOKEN,
)
