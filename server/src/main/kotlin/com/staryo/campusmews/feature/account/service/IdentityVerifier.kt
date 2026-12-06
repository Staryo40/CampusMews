package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.protocol.request.CredentialKind

interface IdentityVerifier {
    val provider: String

    // the provider's id for the account, or null when the credential doesn't check out; loopback: a desktop code
    fun accountIdOf(
        credential: String,
        kind: CredentialKind,
        loopback: Loopback? = null,
    ): String?
}
