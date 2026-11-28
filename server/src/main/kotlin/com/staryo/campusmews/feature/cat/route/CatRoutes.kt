package com.staryo.campusmews.feature.cat.route

import com.staryo.campusmews.feature.account.route.viewerIdOf
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.common.route.idOf
import com.staryo.campusmews.plugin.PLAYER_AUTH
import com.staryo.campusmews.plugin.blocking
import io.ktor.server.auth.authenticate
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.koin.ktor.ext.inject

fun Route.catRoutes() {
    val catService by inject<CatService>()

    authenticate(PLAYER_AUTH, optional = true) {
        get("/cats") {
            call.respond(blocking { catService.summaries(viewerIdOf(call)) })
        }

        get("/cats/{id}") {
            val id = idOf(call, "id")
            val detail = blocking { catService.detail(id, viewerIdOf(call)) } ?: throw NotFoundException()
            
            call.respond(detail)
        }
    }
}
