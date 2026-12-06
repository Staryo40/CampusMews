package com.staryo.campusmews.feature.account.service

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.exceptions.JWTVerificationException
import com.staryo.campusmews.config.AuthConfig
import java.util.Date
import kotlin.time.Duration
import kotlin.uuid.Uuid

private const val ISSUER = "itbcatproject"
private const val ACCESS_AUDIENCE = "itbcatproject-access"
private const val SIGNUP_AUDIENCE = "itbcatproject-signup"
private const val PROVIDER_CLAIM = "provider"
private const val ACCOUNT_CLAIM = "account"
private const val PLAYER_CLAIM = "player"

class TokenService(
    private val config: AuthConfig,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    private val algorithm = Algorithm.HMAC256(config.jwtSecret)

    fun issueAccessToken(userId: Uuid): String =
        JWT
            .create()
            .withIssuer(ISSUER)
            .withAudience(ACCESS_AUDIENCE)
            .withSubject(userId.toString())
            .withExpiresAt(expiryAfter(config.accessTokenLifetime))
            .sign(algorithm)

    fun issueSignupToken(identity: SignupIdentity): String =
        JWT
            .create()
            .withIssuer(ISSUER)
            .withAudience(SIGNUP_AUDIENCE)
            .withClaim(PROVIDER_CLAIM, identity.provider)
            .withClaim(ACCOUNT_CLAIM, identity.providerAccountId)
            .withClaim(PLAYER_CLAIM, identity.playerId.toString())
            .withExpiresAt(expiryAfter(config.signupTokenLifetime))
            .sign(algorithm)

    fun accessVerifier(): JWTVerifier = verifierFor(ACCESS_AUDIENCE)

    fun readAccessToken(token: String): Uuid? =
        try {
            Uuid.parse(accessVerifier().verify(token).subject)
        } catch (e: JWTVerificationException) {
            null
        }

    fun readSignupToken(token: String): SignupIdentity? =
        try {
            val decoded = verifierFor(SIGNUP_AUDIENCE).verify(token)
            SignupIdentity(
                decoded.getClaim(PROVIDER_CLAIM).asString(),
                decoded.getClaim(ACCOUNT_CLAIM).asString(),
                Uuid.parse(decoded.getClaim(PLAYER_CLAIM).asString()),
            )
        } catch (e: JWTVerificationException) {
            null
        }

    private fun verifierFor(audience: String): JWTVerifier =
        JWT
            .require(algorithm)
            .withIssuer(ISSUER)
            .withAudience(audience)
            .build()

    private fun expiryAfter(lifetime: Duration) = Date(nowMillis() + lifetime.inWholeMilliseconds)
}
