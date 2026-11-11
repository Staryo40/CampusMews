package com.staryo.catgo.feature.account.route

import com.staryo.catgo.feature.account.service.AccountService
import com.staryo.catgo.feature.account.service.IdentityVerifier
import com.staryo.catgo.feature.account.service.SignInResult
import com.staryo.catgo.feature.common.rule.image.ImageRejected
import com.staryo.catgo.plugin.PLAYER_AUTH
import com.staryo.catgo.plugin.blocking
import com.staryo.catgo.protocol.error.ErrorCode
import com.staryo.catgo.protocol.request.CompleteSignup
import com.staryo.catgo.protocol.request.SetUsername
import com.staryo.catgo.protocol.request.SignIn
import com.staryo.catgo.protocol.response.SignInResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.request.contentLength
import io.ktor.server.request.receive
import io.ktor.server.request.receiveMultipart
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray
import org.koin.ktor.ext.inject
import kotlin.uuid.Uuid

private const val PHOTO_PART = "photo"
private const val PHOTO_LIMIT_BYTES = 15L * 1024 * 1024
private const val FORM_OVERHEAD_BYTES = 64L * 1024

fun Route.accountRoutes() {
    val accountService by inject<AccountService>()
    val verifiers by inject<Map<String, IdentityVerifier>>()

    post("/auth/{provider}") {
        val verifier = verifiers[call.parameters["provider"]] ?: throw NotFoundException()
        val request = call.receive<SignIn>()
        val result = blocking { accountService.signIn(verifier, request.credential) }

        call.respond(responseOf(result))
    }

    post("/account") {
        val request = call.receive<CompleteSignup>()
        val result = blocking { accountService.completeSignup(request.signupToken, request.username) }

        call.respond(HttpStatusCode.Created, responseOf(result))
    }

    authenticate(PLAYER_AUTH) {
        get("/me") {
            val player = blocking { accountService.me(playerIdOf(call)) } ?: throw NotFoundException()

            call.respond(player)
        }

        put("/me/username") {
            val request = call.receive<SetUsername>()

            call.respond(blocking { accountService.rename(playerIdOf(call), request.username) })
        }

        put("/me/avatar") {
            val photo = receivePhoto(call)

            call.respond(blocking { accountService.setAvatar(playerIdOf(call), photo) })
        }

        delete("/me/avatar") {
            call.respond(blocking { accountService.clearAvatar(playerIdOf(call)) })
        }

        delete("/me") {
            blocking { accountService.deleteAccount(playerIdOf(call)) }

            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private fun playerIdOf(call: ApplicationCall): Uuid = call.principal<PlayerPrincipal>()!!.userId

private fun responseOf(result: SignInResult): SignInResponse = when (result) {
    is SignInResult.SignedIn -> SignInResponse.SignedIn(result.accessToken, result.player)
    is SignInResult.NeedsUsername -> SignInResponse.NeedsUsername(result.signupToken)
}

private suspend fun receivePhoto(call: ApplicationCall): ByteArray {
    val length = call.request.contentLength()
    if (length != null && length > PHOTO_LIMIT_BYTES + FORM_OVERHEAD_BYTES) throw ImageRejected(ErrorCode.PHOTO_TOO_LARGE)
    
    var photo: ByteArray? = null
    call.receiveMultipart(formFieldLimit = PHOTO_LIMIT_BYTES).forEachPart { part ->
        if (part is PartData.FileItem && part.name == PHOTO_PART) {
            photo = part.provider().readRemaining().readByteArray()
        }
        part.dispose()
    }

    return photo ?: throw BadRequestException("Missing $PHOTO_PART part")
}
