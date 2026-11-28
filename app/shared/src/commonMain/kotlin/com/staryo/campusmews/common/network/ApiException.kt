package com.staryo.campusmews.common.network

import com.staryo.campusmews.protocol.error.ErrorCode

class ApiException(
    val status: Int?,
    val code: ErrorCode?,
    cause: Throwable? = null,
) : Exception("API call failed (status $status, code $code)", cause)
