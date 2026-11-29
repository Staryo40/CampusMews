package com.staryo.campusmews.feature.capture.route

import com.staryo.campusmews.feature.account.route.playerIdOf
import com.staryo.campusmews.feature.capture.service.CaptureService
import com.staryo.campusmews.feature.common.route.PhotoForm
import com.staryo.campusmews.feature.common.route.idOf
import com.staryo.campusmews.feature.common.route.receivePhotoForm
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.plugin.PLAYER_AUTH
import com.staryo.campusmews.plugin.blocking
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import org.koin.ktor.ext.inject
import kotlin.uuid.Uuid

fun Route.captureRoutes() {
    val captureService by inject<CaptureService>()

    authenticate(PLAYER_AUTH) {
        post("/captures") {
            val form = receivePhotoForm(call)
            val location = GeoLocation(coordinateOf(form, "lat"), coordinateOf(form, "lon"))
            val uploadId = form.fields["uploadId"]?.let { Uuid.parseOrNull(it) ?: throw BadRequestException("Invalid uploadId") }
            val summary = blocking { captureService.upload(playerIdOf(call), form.photo, location, uploadId) }

            call.respond(HttpStatusCode.Created, summary)
        }

        get("/captures/{id}") {
            val id = idOf(call, "id")
            val summary = blocking { captureService.summary(id, playerIdOf(call)) } ?: throw NotFoundException()

            call.respond(summary)
        }

        delete("/me/captures/{id}") {
            val id = idOf(call, "id")
            val deleted = blocking { captureService.delete(id, playerIdOf(call)) }
            if (!deleted) throw NotFoundException()
            
            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private fun coordinateOf(form: PhotoForm, name: String): Double =
    form.fields[name]?.toDoubleOrNull() ?: throw BadRequestException("Missing or invalid $name")
