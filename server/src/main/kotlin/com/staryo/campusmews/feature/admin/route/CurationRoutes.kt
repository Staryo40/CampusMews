package com.staryo.campusmews.feature.admin.route

import com.staryo.campusmews.feature.admin.protocol.request.MergeProfile
import com.staryo.campusmews.feature.admin.protocol.request.MoveDetection
import com.staryo.campusmews.feature.admin.protocol.request.RenameProfile
import com.staryo.campusmews.feature.admin.protocol.request.SetCover
import com.staryo.campusmews.feature.admin.protocol.response.NewCat
import com.staryo.campusmews.feature.admin.service.curation.CurationService
import com.staryo.campusmews.feature.common.route.idOf
import com.staryo.campusmews.plugin.blocking
import io.ktor.http.HttpStatusCode
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import org.koin.ktor.ext.inject

internal fun Route.curationRoutes() {
    val curationService by inject<CurationService>()

    post("/detections/{id}/confirm") {
        val id = idOf(call, "id")
        requireFound(blocking { curationService.confirm(id) })

        call.respond(HttpStatusCode.NoContent)
    }

    post("/detections/{id}/move") {
        val id = idOf(call, "id")
        val request = call.receive<MoveDetection>()
        requireFound(blocking { curationService.move(id, request.profileId) })

        call.respond(HttpStatusCode.NoContent)
    }

    post("/detections/{id}/new-cat") {
        val id = idOf(call, "id")
        val profileId = blocking { curationService.newCat(id) } ?: throw NotFoundException()

        call.respond(HttpStatusCode.Created, NewCat(profileId))
    }

    post("/profiles/{id}/merge") {
        val id = idOf(call, "id")
        val request = call.receive<MergeProfile>()
        if (id == request.intoProfileId) throw BadRequestException("A cat can't be merged into itself")
        requireFound(blocking { curationService.merge(id, request.intoProfileId) })

        call.respond(HttpStatusCode.NoContent)
    }

    put("/profiles/{id}/name") {
        val id = idOf(call, "id")
        val request = call.receive<RenameProfile>()
        requireFound(blocking { curationService.rename(id, request.name) })

        call.respond(HttpStatusCode.NoContent)
    }

    put("/profiles/{id}/cover") {
        val id = idOf(call, "id")
        val request = call.receive<SetCover>()
        requireFound(blocking { curationService.setThumbnail(id, request.captureId) })

        call.respond(HttpStatusCode.NoContent)
    }
}

private fun requireFound(found: Boolean) {
    if (!found) throw NotFoundException()
}
