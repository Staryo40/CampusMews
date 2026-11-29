package com.staryo.campusmews.protocol.error

import kotlinx.serialization.Serializable

@Serializable
enum class ErrorCode {
    USERNAME_TAKEN,
    CAPTURE_NOT_PROCESSED,
    NOT_SIGNED_IN,
    OUTSIDE_CAMPUS,
    USERNAME_INVALID,
    NOT_FOUND,
    INVALID_REQUEST,
    ADMIN_ONLY,
    SERVER_ERROR,
    IMAGE_INVALID,
    PHOTO_TOO_LARGE,
    APP_TOO_OLD,
}
