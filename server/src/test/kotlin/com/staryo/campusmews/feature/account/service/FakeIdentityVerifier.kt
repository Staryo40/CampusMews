package com.staryo.campusmews.feature.account.service

internal class FakeIdentityVerifier(override val provider: String = "google") : IdentityVerifier {
    override fun accountIdOf(credential: String): String? = credential.takeIf { it.startsWith("account-") }
}
