package com.staryo.campusmews.feature.zone.route

import com.staryo.campusmews.feature.zone.service.MapService
import com.staryo.campusmews.plugin.blocking
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.koin.ktor.ext.inject

fun Route.mapRoutes() {
    val mapService by inject<MapService>()

    get("/map") {
        call.respond(blocking { mapService.map() })
    }
}
