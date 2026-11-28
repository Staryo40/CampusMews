package com.staryo.campusmews.feature.admin.route

import com.staryo.campusmews.feature.admin.service.curation.RemovalService
import com.staryo.campusmews.feature.common.route.idOf
import com.staryo.campusmews.plugin.blocking
import io.ktor.http.HttpStatusCode
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import org.koin.ktor.ext.inject

internal fun Route.removalRoutes() {
    val removalService by inject<RemovalService>()

    delete("/detections/{id}") {
        val id = idOf(call, "id")
        if (!blocking { removalService.removeDetection(id) }) throw NotFoundException()

        call.respond(HttpStatusCode.NoContent)
    }
}
