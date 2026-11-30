package com.staryo.campusmews.feature.account.service

const val MOCK_PROVIDER = "mock"
const val SAMPLE_ACCOUNT = "sample"

class MockIdentityVerifier : IdentityVerifier {
    override val provider: String = MOCK_PROVIDER
    // the credential is the account: "sample" is the seeded sample player, any other value a new player
    override fun accountIdOf(credential: String): String? = credential.trim().ifBlank { null }
}
