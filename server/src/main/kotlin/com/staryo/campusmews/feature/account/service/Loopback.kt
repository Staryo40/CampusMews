package com.staryo.campusmews.feature.account.service

import java.net.URI
import java.net.URISyntaxException

// where a desktop sign-in came back to, and the PKCE verifier that goes with its code
data class Loopback(
    val redirectUri: String,
    val codeVerifier: String?,
) {
    companion object {
        // only this computer's own address is accepted; null for anything else
        fun of(
            redirectUri: String?,
            codeVerifier: String?,
        ): Loopback? {
            val uri =
                try {
                    URI(redirectUri ?: return null)
                } catch (_: URISyntaxException) {
                    return null
                }
            val local = uri.scheme == "http" && (uri.host == "127.0.0.1" || uri.host == "localhost") && uri.port > 0

            return if (local) Loopback(redirectUri, codeVerifier) else null
        }
    }
}
