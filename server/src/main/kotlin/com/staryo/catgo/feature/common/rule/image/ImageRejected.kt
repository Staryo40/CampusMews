package com.staryo.catgo.feature.common.rule.image

import com.staryo.catgo.protocol.error.ErrorCode

class ImageRejected(val code: ErrorCode) : Exception(code.name)
