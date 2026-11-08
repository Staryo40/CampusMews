package com.staryo.catgo.feature.capture.service

import com.staryo.catgo.protocol.error.ErrorCode

class CaptureRejected(val code: ErrorCode) : Exception(code.name)
