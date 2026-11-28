package com.staryo.campusmews.common.network

import com.staryo.campusmews.protocol.error.ErrorCode
import kotlin.test.Test
import kotlin.test.assertEquals

class FailureOfTest {
    @Test
    fun noStatusIsUnreachable() {
        assertEquals(Failure.Unreachable, failureOf(ApiException(null, null)))
    }

    @Test
    fun answerWithCodeIsRejectedWithThatCode() {
        assertEquals(Failure.Rejected(ErrorCode.USERNAME_TAKEN), failureOf(ApiException(409, ErrorCode.USERNAME_TAKEN)))
    }

    @Test
    fun answerWithoutCodeIsRejectedWithoutCode() {
        assertEquals(Failure.Rejected(null), failureOf(ApiException(502, null)))
    }
}
