package com.staryo.catgo.config

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

data class AuthConfig(
    val jwtSecret: String,
    val accessTokenLifetime: Duration = 30.days,
    val signupTokenLifetime: Duration = 15.minutes,
) {
    companion object {
        fun fromEnvironment(): AuthConfig = AuthConfig(
            jwtSecret = System.getenv("JWT_SECRET")?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Environment variable JWT_SECRET is not set"),
        )
    }
}
