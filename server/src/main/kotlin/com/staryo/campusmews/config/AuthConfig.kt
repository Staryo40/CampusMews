package com.staryo.campusmews.config

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

// a provider's OAuth client, for exchanging codes
data class OAuthClient(
    val id: String,
    val secret: String,
)

data class AuthConfig(
    val jwtSecret: String,
    val googleClientIds: List<String>,
    val mockAuth: Boolean,
    val accessTokenLifetime: Duration = 30.days,
    val signupTokenLifetime: Duration = 7.days,
    val googleWeb: OAuthClient? = null,
    val googleDesktop: OAuthClient? = null,
    val github: OAuthClient? = null,
    // this server as the providers' callbacks see it
    val publicUrl: String = "http://localhost:8080",
    // where the web app opens, to hand it a code
    val webAppUrl: String = "http://localhost:8081",
) {
    companion object {
        fun fromEnvironment(): AuthConfig =
            AuthConfig(
                jwtSecret =
                    System.getenv("JWT_SECRET")?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("Environment variable JWT_SECRET is not set"),
                googleClientIds =
                    listOf("GOOGLE_OAUTH_WEB_CLIENT_ID", "GOOGLE_OAUTH_DESKTOP_CLIENT_ID")
                        .mapNotNull { System.getenv(it)?.takeIf { id -> id.isNotBlank() } },
                mockAuth = System.getenv("MOCK_AUTH") == "on",
                googleWeb = clientOf("GOOGLE_OAUTH_WEB_CLIENT_ID", "GOOGLE_OAUTH_WEB_CLIENT_SECRET"),
                googleDesktop = clientOf("GOOGLE_OAUTH_DESKTOP_CLIENT_ID", "GOOGLE_OAUTH_DESKTOP_CLIENT_SECRET"),
                github = clientOf("GITHUB_OAUTH_CLIENT_ID", "GITHUB_OAUTH_CLIENT_SECRET"),
                publicUrl = System.getenv("PUBLIC_BASE_URL")?.takeIf { it.isNotBlank() }?.trimEnd('/') ?: "http://localhost:8080",
                webAppUrl = System.getenv("WEB_APP_URL")?.takeIf { it.isNotBlank() }?.trimEnd('/') ?: "http://localhost:8081",
            )

        private fun clientOf(
            idKey: String,
            secretKey: String,
        ): OAuthClient? {
            val id = System.getenv(idKey)?.takeIf { it.isNotBlank() } ?: return null
            val secret = System.getenv(secretKey)?.takeIf { it.isNotBlank() } ?: return null

            return OAuthClient(id, secret)
        }
    }

    fun callbackUrl(provider: String): String = "$publicUrl/auth/$provider/callback"
}
