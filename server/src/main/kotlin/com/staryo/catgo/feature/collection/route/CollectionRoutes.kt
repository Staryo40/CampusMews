package com.staryo.catgo.feature.collection.route

import com.staryo.catgo.feature.account.route.playerIdOf
import com.staryo.catgo.feature.collection.service.CollectionService
import com.staryo.catgo.plugin.PLAYER_AUTH
import com.staryo.catgo.plugin.blocking
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.koin.ktor.ext.inject

fun Route.collectionRoutes() {
    val collectionService by inject<CollectionService>()

    authenticate(PLAYER_AUTH) {
        get("/me/collection") {
            call.respond(blocking { collectionService.personalCollection(playerIdOf(call)) })
        }

        get("/me/stats") {
            call.respond(blocking { collectionService.stats(playerIdOf(call)) })
        }

        get("/me/captures") {
            call.respond(blocking { collectionService.history(playerIdOf(call)) })
        }
    }
}
