package com.staryo.catgo.feature.account.service

interface IdentityVerifier {
    val provider: String

    fun accountIdOf(credential: String): String?
}
