package com.staryo.campusmews.feature.common.rule.image

import com.staryo.campusmews.protocol.error.ErrorCode

class ImageRejected(
    val code: ErrorCode,
) : Exception(code.name)
