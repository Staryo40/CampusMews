package com.staryo.catgo.common.network

import com.staryo.catgo.protocol.error.ErrorCode

sealed interface Failure {
    data object Unreachable : Failure
    data class Rejected(val code: ErrorCode?) : Failure
}
