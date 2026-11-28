package com.staryo.campusmews.feature.account.service

interface IdentityVerifier {
    val provider: String

    fun accountIdOf(credential: String): String?
}
