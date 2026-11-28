package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.config.AuthConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

class TokenServiceTest {
    private val config = AuthConfig(jwtSecret = "test-secret", googleClientIds = emptyList(), mockAuth = false)
    private val tokens = TokenService(config)
    private val userId = Uuid.random()
    private val identity = SignupIdentity("google", "account-1")

    @Test
    fun accessTokenRoundTrips() {
        assertEquals(userId, tokens.readAccessToken(tokens.issueAccessToken(userId)))
    }

    @Test
    fun signupTokenRoundTrips() {
        assertEquals(identity, tokens.readSignupToken(tokens.issueSignupToken(identity)))
    }

    @Test
    fun expiredAccessTokenIsRejected() {
        val issuedLongAgo = TokenService(config) { System.currentTimeMillis() - 31.days.inWholeMilliseconds }

        assertNull(tokens.readAccessToken(issuedLongAgo.issueAccessToken(userId)))
    }

    @Test
    fun expiredSignupTokenIsRejected() {
        val issuedLongAgo = TokenService(config) { System.currentTimeMillis() - 16.minutes.inWholeMilliseconds }

        assertNull(tokens.readSignupToken(issuedLongAgo.issueSignupToken(identity)))
    }

    @Test
    fun signupTokenIsNotAnAccessToken() {
        assertNull(tokens.readAccessToken(tokens.issueSignupToken(identity)))
    }

    @Test
    fun accessTokenIsNotASignupToken() {
        assertNull(tokens.readSignupToken(tokens.issueAccessToken(userId)))
    }

    @Test
    fun tokenSignedWithAnotherSecretIsRejected() {
        val other = TokenService(config.copy(jwtSecret = "other-secret"))

        assertNull(tokens.readAccessToken(other.issueAccessToken(userId)))
    }

    @Test
    fun garbageIsRejected() {
        assertNull(tokens.readAccessToken("not-a-token"))
        assertNull(tokens.readSignupToken("not-a-token"))
    }
}
