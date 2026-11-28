package com.staryo.campusmews.config

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

data class AuthConfig(
    val jwtSecret: String,
    val googleClientIds: List<String>,
    val mockAuth: Boolean,
    val accessTokenLifetime: Duration = 30.days,
    val signupTokenLifetime: Duration = 15.minutes,
) {
    companion object {
        fun fromEnvironment(): AuthConfig = AuthConfig(
            jwtSecret = System.getenv("JWT_SECRET")?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Environment variable JWT_SECRET is not set"),
            googleClientIds = listOf("GOOGLE_OAUTH_WEB_CLIENT_ID", "GOOGLE_OAUTH_DESKTOP_CLIENT_ID")
                .mapNotNull { System.getenv(it)?.takeIf { id -> id.isNotBlank() } },
            mockAuth = System.getenv("MOCK_AUTH") == "on",
        )
    }
}
