package com.staryo.catgo.common.network

import com.staryo.catgo.protocol.error.ErrorCode

class ApiException(
    val status: Int?,
    val code: ErrorCode?,
    cause: Throwable? = null,
) : Exception("API call failed (status $status, code $code)", cause)
