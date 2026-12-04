package com.staryo.campusmews.protocol.request

import kotlinx.serialization.Serializable

// what a sign-in sends: the provider's ID token, or a code the server exchanges for the account
@Serializable
enum class CredentialKind { ID_TOKEN, CODE }
