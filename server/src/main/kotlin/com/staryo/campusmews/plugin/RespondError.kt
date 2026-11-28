package com.staryo.campusmews.plugin

import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond

suspend fun ApplicationCall.respondError(code: ErrorCode) {
    respond(httpStatusOf(code), ApiError(code))
}
