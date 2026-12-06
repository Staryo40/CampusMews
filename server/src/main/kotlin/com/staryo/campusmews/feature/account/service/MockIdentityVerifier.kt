package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.protocol.request.CredentialKind

const val MOCK_PROVIDER = "mock"
const val SAMPLE_ACCOUNT = "sample"

class MockIdentityVerifier : IdentityVerifier {
    override val provider: String = MOCK_PROVIDER

    // the credential is the account: "sample" is the seeded sample player, any other value a new player
    override fun accountIdOf(
        credential: String,
        kind: CredentialKind,
        loopback: Loopback?,
    ): String? = credential.trim().ifBlank { null }
}
