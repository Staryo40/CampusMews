package com.staryo.catgo.feature.cat.route

import com.staryo.catgo.feature.account.route.PlayerPrincipal
import com.staryo.catgo.feature.cat.service.CatService
import com.staryo.catgo.plugin.PLAYER_AUTH
import com.staryo.catgo.plugin.blocking
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.koin.ktor.ext.inject
import kotlin.uuid.Uuid

fun Route.catRoutes() {
    val catService by inject<CatService>()

    authenticate(PLAYER_AUTH, optional = true) {
        get("/cats") {
            call.respond(blocking { catService.summaries(viewerIdOf(call)) })
        }

        get("/cats/{id}") {
            val id = Uuid.parseOrNull(call.parameters["id"].orEmpty()) ?: throw NotFoundException()
            val detail = blocking { catService.detail(id, viewerIdOf(call)) } ?: throw NotFoundException()
            
            call.respond(detail)
        }
    }
}

private fun viewerIdOf(call: ApplicationCall): Uuid? = call.principal<PlayerPrincipal>()?.userId
