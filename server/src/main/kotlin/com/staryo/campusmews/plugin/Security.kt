package com.staryo.campusmews.plugin

import com.staryo.campusmews.feature.account.route.PlayerPrincipal
import com.staryo.campusmews.feature.account.service.AccountService
import com.staryo.campusmews.feature.account.service.TokenService
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.jwt
import org.koin.ktor.ext.get
import org.koin.ktor.ext.inject
import kotlin.uuid.Uuid

const val PLAYER_AUTH = "player"

fun Application.configureSecurity() {
    val tokenService = get<TokenService>()
    val accountService by inject<AccountService>()

    install(Authentication) {
        jwt(PLAYER_AUTH) {
            verifier(tokenService.accessVerifier())
            validate { credential ->
                credential.payload.subject
                    ?.let { Uuid.parseOrNull(it) }
                    ?.takeIf { accountService.me(it) != null }
                    ?.let { PlayerPrincipal(it) }
            }
            challenge { _, _ -> call.respondError(ErrorCode.NOT_SIGNED_IN) }
        }
    }
}
