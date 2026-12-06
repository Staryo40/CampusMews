package com.staryo.campusmews.feature.capture.api

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.protocol.ApiJson
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CaptureApiTest {
    private val captureId = Uuid.parse("1b4e28ba-2fa1-11d2-883f-0016d3cca427")
    private val summary =
        CaptureSummary(
            captureId = captureId,
            imageUrl = "http://server.test/images/captures/b.jpg",
            takenAt = Instant.parse("2026-11-02T04:00:00Z"),
            location = GeoLocation(-6.8908, 107.6105),
            locationName = "Labtek V",
            main =
                CatReveal(
                    Box(10, 20, 300, 400),
                    RevealTier.MATCHED,
                    sampleCat(caughtByMe = true),
                    1,
                    false,
                    Instant.parse("2026-11-02T04:00:00Z"),
                    null,
                ),
            others = emptyList(),
        )

    @Test
    fun uploadPostsThePhotoAndLocation() =
        runTest {
            val recording = RecordingEngine(ApiJson.encodeToString(summary), HttpStatusCode.Created)

            val uploadId = Uuid.parse("5f0c3e1a-8b2d-4c6e-9a7f-1d3b5e7c9a2b")
            val result = CaptureApi(recording.client()).upload(byteArrayOf(1, 2, 3), GeoLocation(-6.8908, 107.6105), uploadId)
            val body = recording.bodyText()

            assertEquals(HttpMethod.Post, recording.request.method)
            assertEquals("/api/captures", recording.request.url.encodedPath)
            assertTrue("Content-Disposition: form-data; name=\"photo\"; filename=\"photo.jpg\"" in body, body)
            assertEquals("-6.8908", fieldValue(body, "lat"))
            assertEquals("107.6105", fieldValue(body, "lon"))
            assertEquals(uploadId.toString(), fieldValue(body, "uploadId"))
            assertEquals(summary, result)
        }

    @Test
    fun deleteDeletesOneOfMyCaptures() =
        runTest {
            val recording = RecordingEngine()

            CaptureApi(recording.client()).delete(captureId)

            assertEquals(HttpMethod.Delete, recording.request.method)
            assertEquals("/api/me/captures/$captureId", recording.request.url.encodedPath)
        }

    @Test
    fun summaryGetsOneCapture() =
        runTest {
            val recording = RecordingEngine(ApiJson.encodeToString(summary))

            val result = CaptureApi(recording.client()).summary(captureId)

            assertEquals(HttpMethod.Get, recording.request.method)
            assertEquals("/api/captures/$captureId", recording.request.url.encodedPath)
            assertEquals(summary, result)
        }

    private fun fieldValue(
        body: String,
        name: String,
    ): String {
        val afterName = body.substringAfter("name=\"$name\"")

        return afterName.substringAfter("\r\n\r\n").substringBefore("\r\n")
    }
}
