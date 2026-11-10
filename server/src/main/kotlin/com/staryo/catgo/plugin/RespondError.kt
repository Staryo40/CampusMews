package com.staryo.catgo.plugin

import com.staryo.catgo.protocol.error.ApiError
import com.staryo.catgo.protocol.error.ErrorCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respond

suspend fun ApplicationCall.respondError(code: ErrorCode) {
    respond(httpStatusOf(code), ApiError(code))
}
