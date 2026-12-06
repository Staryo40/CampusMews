package com.staryo.campusmews.common.network

import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TokenHeaderTest {
    private val recording = RecordingEngine()

    @Test
    fun tokenIsSentAsBearer() =
        runTest {
            recording.client(token = "abc").get("api/me")

            assertEquals("Bearer abc", recording.request.headers[HttpHeaders.Authorization])
        }

    @Test
    fun noTokenSendsNoHeader() =
        runTest {
            recording.client(token = null).get("api/cats")

            assertNull(recording.request.headers[HttpHeaders.Authorization])
        }
}
