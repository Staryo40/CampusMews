package com.staryo.campusmews.feature.capture.service

import com.staryo.campusmews.protocol.error.ErrorCode

class CaptureRejected(
    val code: ErrorCode,
) : Exception(code.name)
