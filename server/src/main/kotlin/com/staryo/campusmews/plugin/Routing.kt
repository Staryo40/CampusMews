package com.staryo.campusmews.plugin

import com.staryo.campusmews.feature.account.route.accountRoutes
import com.staryo.campusmews.feature.account.route.authCallbackRoutes
import com.staryo.campusmews.feature.admin.route.adminRoutes
import com.staryo.campusmews.feature.capture.route.captureRoutes
import com.staryo.campusmews.feature.cat.route.catRoutes
import com.staryo.campusmews.feature.collection.route.collectionRoutes
import com.staryo.campusmews.feature.zone.route.mapRoutes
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
        webApp()
        authCallbackRoutes()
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
