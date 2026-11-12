package com.staryo.catgo.plugin

import com.staryo.catgo.feature.account.route.accountRoutes
import com.staryo.catgo.feature.admin.route.adminRoutes
import com.staryo.catgo.feature.capture.route.captureRoutes
import com.staryo.catgo.feature.cat.route.catRoutes
import com.staryo.catgo.feature.collection.route.collectionRoutes
import com.staryo.catgo.feature.zone.route.mapRoutes
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.configureRouting() {
    routing {
        get("/health") {
            call.respond(HttpStatusCode.OK)
        }
        localImages()
        route("/api") {
            accountRoutes()
            catRoutes()
            collectionRoutes()
            mapRoutes()
            captureRoutes()
            adminRoutes()
        }
    }
}
