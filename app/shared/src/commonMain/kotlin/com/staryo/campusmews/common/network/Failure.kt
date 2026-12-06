package com.staryo.campusmews.common.network

import com.staryo.campusmews.protocol.error.ErrorCode

sealed interface Failure {
    data object Unreachable : Failure

    data class Rejected(
        val code: ErrorCode?,
    ) : Failure
}
