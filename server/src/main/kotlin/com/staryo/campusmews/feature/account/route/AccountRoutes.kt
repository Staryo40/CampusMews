package com.staryo.campusmews.feature.account.route

import com.staryo.campusmews.config.AuthConfig
import com.staryo.campusmews.feature.account.service.AccountService
import com.staryo.campusmews.feature.account.service.IdentityVerifier
import com.staryo.campusmews.feature.account.service.Loopback
import com.staryo.campusmews.feature.account.service.MOCK_PROVIDER
import com.staryo.campusmews.feature.account.service.SignInResult
import com.staryo.campusmews.feature.common.route.receivePhotoForm
import com.staryo.campusmews.plugin.PLAYER_AUTH
import com.staryo.campusmews.plugin.blocking
import com.staryo.campusmews.protocol.request.CompleteSignup
import com.staryo.campusmews.protocol.request.SetUsername
import com.staryo.campusmews.protocol.request.SignIn
import com.staryo.campusmews.protocol.response.AuthOptions
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import org.koin.ktor.ext.inject

fun Route.accountRoutes() {
    val accountService by inject<AccountService>()
    val verifiers by inject<Map<String, IdentityVerifier>>()
    val config by inject<AuthConfig>()

    get("/auth") {
        val mock = verifiers.values.any { it.provider == MOCK_PROVIDER }
        val options =
            if (mock) {
                AuthOptions(mock = true, samplePlayer = blocking { accountService.samplePlayer() })
            } else {
                AuthOptions(
                    mock = false,
                    samplePlayer = null,
                    googleClientId = config.googleWeb?.id.takeIf { "google" in verifiers },
                    githubClientId = config.github?.id.takeIf { "github" in verifiers },
                    googleDesktopClientId = config.googleDesktop?.id.takeIf { "google" in verifiers },
                    publicUrl = config.publicUrl,
                )
            }

        call.respond(options)
    }

    post("/auth/{provider}") {
        val verifier = verifiers[call.parameters["provider"]] ?: throw NotFoundException()
        val request = call.receive<SignIn>()
        // a redirect address other than this computer's own is refused
        val loopback =
            request.redirectUri?.let {
                Loopback.of(it, request.codeVerifier)
                    ?: throw BadRequestException("Not a loopback address")
            }
        val result = blocking { accountService.signIn(verifier, request.credential, request.kind, loopback) }

        call.respond(responseOf(result))
    }

    post("/account") {
        val request = call.receive<CompleteSignup>()
        val result = blocking { accountService.completeSignup(request.signupToken, request.username) }

        call.respond(HttpStatusCode.Created, responseOf(result))
    }

    authenticate(PLAYER_AUTH) {
        get("/me") {
            val me = blocking { accountService.me(playerIdOf(call)) } ?: throw NotFoundException()

            call.respond(me)
        }

        put("/me/username") {
            val request = call.receive<SetUsername>()

            call.respond(blocking { accountService.rename(playerIdOf(call), request.username) })
        }

        put("/me/avatar") {
            val photo = receivePhotoForm(call).photo

            call.respond(blocking { accountService.setAvatar(playerIdOf(call), photo) })
        }

        delete("/me/avatar") {
            call.respond(blocking { accountService.clearAvatar(playerIdOf(call)) })
        }

        delete("/me") {
            val withPhotos =
                when (call.request.queryParameters["photos"]) {
                    null -> false
                    "delete" -> true
                    else -> throw BadRequestException("Invalid photos")
                }
            blocking { accountService.deleteAccount(playerIdOf(call), withPhotos) }

            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private fun responseOf(result: SignInResult): SignInResponse =
    when (result) {
        is SignInResult.SignedIn -> SignInResponse.SignedIn(result.accessToken, result.me)
        is SignInResult.NeedsUsername -> SignInResponse.NeedsUsername(result.signupToken, result.playerId)
    }
