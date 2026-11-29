package com.staryo.campusmews.feature.account.service

class MockIdentityVerifier : IdentityVerifier {
    override val provider: String = "mock"
    // the credential is the account: "sample" is the seeded sample player, any other value a new player
    override fun accountIdOf(credential: String): String? = credential.trim().ifBlank { null }
}
