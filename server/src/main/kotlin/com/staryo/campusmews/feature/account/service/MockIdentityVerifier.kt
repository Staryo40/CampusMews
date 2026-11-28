package com.staryo.campusmews.feature.account.service

class MockIdentityVerifier : IdentityVerifier {
    override val provider: String = "mock"
    override fun accountIdOf(credential: String): String = "reviewer"
}
