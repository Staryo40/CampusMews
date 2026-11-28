package com.staryo.campusmews.feature.admin.route

import com.staryo.campusmews.plugin.PLAYER_AUTH
import io.ktor.server.auth.authenticate
import io.ktor.server.routing.Route
import io.ktor.server.routing.route

fun Route.adminRoutes() {
    authenticate(PLAYER_AUTH) {
        route("/admin") {
            install(AdminOnly)
            adminListRoutes()
            curationRoutes()
            removalRoutes()
        }
    }
}
