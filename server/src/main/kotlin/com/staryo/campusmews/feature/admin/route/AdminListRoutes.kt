package com.staryo.campusmews.feature.admin.route

import com.staryo.campusmews.feature.admin.service.profile.AdminProfileService
import com.staryo.campusmews.feature.admin.service.review.ReviewService
import com.staryo.campusmews.plugin.blocking
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.koin.ktor.ext.inject

internal fun Route.adminListRoutes() {
    val reviewService by inject<ReviewService>()
    val adminProfileService by inject<AdminProfileService>()

    get("/review") {
        call.respond(blocking { reviewService.queue() })
    }

    get("/profiles") {
        call.respond(blocking { adminProfileService.profiles() })
    }
}
