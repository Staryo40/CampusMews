package com.staryo.campusmews.plugin

import com.staryo.campusmews.protocol.APP_VERSION_HEADER
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.server.application.Application
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.application.install

// calls without a readable version (admin tool, health checks, curl) pass; only an app older than the minimum is refused
fun Application.configureAppVersionCheck(minimum: Int) {
    install(
        createApplicationPlugin("AppVersionCheck") {
            onCall { call ->
                val version = call.request.headers[APP_VERSION_HEADER]?.toIntOrNull() ?: return@onCall
                if (version < minimum) call.respondError(ErrorCode.APP_TOO_OLD)
            }
        },
    )
}
