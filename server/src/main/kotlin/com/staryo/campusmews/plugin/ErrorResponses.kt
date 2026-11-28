package com.staryo.campusmews.plugin

import com.staryo.campusmews.feature.account.service.AccountRejected
import com.staryo.campusmews.feature.capture.service.CaptureRejected
import com.staryo.campusmews.feature.common.rule.image.ImageRejected
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.CannotTransformContentToTypeException
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.plugins.statuspages.StatusPages

fun Application.configureErrorResponses() {
    install(StatusPages) {
        exception<AccountRejected> { call, cause -> call.respondError(cause.code) }
        exception<CaptureRejected> { call, cause -> call.respondError(cause.code) }
        exception<ImageRejected> { call, cause -> call.respondError(cause.code) }
        exception<BadRequestException> { call, _ -> call.respondError(ErrorCode.INVALID_REQUEST) }
        exception<CannotTransformContentToTypeException> { call, _ -> call.respondError(ErrorCode.INVALID_REQUEST) }
        exception<NotFoundException> { call, _ -> call.respondError(ErrorCode.NOT_FOUND) }
        exception<Throwable> { call, cause ->
            call.application.log.error("Unhandled error on ${call.request.local.uri}", cause)
            call.respondError(ErrorCode.SERVER_ERROR)
        }
        status(HttpStatusCode.NotFound) { call, _ -> call.respondError(ErrorCode.NOT_FOUND) }
    }
}
