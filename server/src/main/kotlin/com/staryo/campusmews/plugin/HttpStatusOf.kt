package com.staryo.campusmews.plugin

import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.http.HttpStatusCode

fun httpStatusOf(code: ErrorCode): HttpStatusCode =
    when (code) {
        ErrorCode.NOT_SIGNED_IN -> HttpStatusCode.Unauthorized
        ErrorCode.ADMIN_ONLY -> HttpStatusCode.Forbidden
        ErrorCode.OUTSIDE_CAMPUS -> HttpStatusCode.Forbidden
        ErrorCode.NOT_FOUND -> HttpStatusCode.NotFound
        ErrorCode.USERNAME_TAKEN -> HttpStatusCode.Conflict
        ErrorCode.USERNAME_INVALID -> HttpStatusCode.UnprocessableEntity
        ErrorCode.CAPTURE_NOT_PROCESSED -> HttpStatusCode.UnprocessableEntity
        ErrorCode.INVALID_REQUEST -> HttpStatusCode.BadRequest
        ErrorCode.SERVER_ERROR -> HttpStatusCode.InternalServerError
        ErrorCode.IMAGE_INVALID -> HttpStatusCode.UnprocessableEntity
        ErrorCode.PHOTO_TOO_LARGE -> HttpStatusCode.PayloadTooLarge
        ErrorCode.APP_TOO_OLD -> HttpStatusCode.UpgradeRequired
    }
