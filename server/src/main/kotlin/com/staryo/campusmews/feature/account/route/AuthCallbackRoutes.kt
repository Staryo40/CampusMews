package com.staryo.campusmews.feature.account.route

import com.staryo.campusmews.config.AuthConfig
import com.staryo.campusmews.feature.account.service.IdentityVerifier
import io.ktor.http.URLBuilder
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.response.respondRedirect
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import org.koin.ktor.ext.inject

const val ANDROID_TARGET = "android"
const val WEB_TARGET = "web"

// a provider sends the browser here; only the code and state go on, to the app that asked
fun Route.authCallbackRoutes() {
    val verifiers by inject<Map<String, IdentityVerifier>>()
    val config by inject<AuthConfig>()

    get("/auth/{provider}/callback") {
        val provider = call.parameters["provider"]?.takeIf { it in verifiers } ?: throw NotFoundException()
        val state = call.request.queryParameters["state"] ?: throw BadRequestException("Missing state")
        // the state starts with the app that made it: "<target>.<random>"
        val target =
            when (state.substringBefore('.')) {
                ANDROID_TARGET -> "campusmews://auth/$provider"
                WEB_TARGET -> "${config.webAppUrl}/"
                else -> throw BadRequestException("Unknown target")
            }
        val forward =
            URLBuilder(target).apply {
                parameters.append("provider", provider)
                parameters.append("state", state)
                listOf("code", "error").forEach { key -> call.request.queryParameters[key]?.let { parameters.append(key, it) } }
            }

        call.respondRedirect(forward.buildString())
    }
}
