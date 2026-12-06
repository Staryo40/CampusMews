package com.staryo.campusmews.feature.collection.api

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.feature.account.sampleStats
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.protocol.ApiJson
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CollectionApiTest {
    @Test
    fun personalCollectionGetsMyCats() =
        runTest {
            val cats = listOf(sampleCat(caughtByMe = true))
            val recording = RecordingEngine(ApiJson.encodeToString(cats))

            val result = CollectionApi(recording.client()).personalCollection()

            assertGet(recording, "/api/me/collection")
            assertEquals(cats, result)
        }

    @Test
    fun statsGetsMyCounts() =
        runTest {
            val stats = sampleStats(catsMet = 3, photosThisWeek = 7)
            val recording = RecordingEngine(ApiJson.encodeToString(stats))

            val result = CollectionApi(recording.client()).stats()

            assertGet(recording, "/api/me/stats")
            assertEquals(stats, result)
        }

    @Test
    fun historyGetsMyCaptures() =
        runTest {
            val entry =
                CaptureHistoryEntry(
                    captureId = Uuid.parse("1b4e28ba-2fa1-11d2-883f-0016d3cca427"),
                    takenAt = Instant.parse("2026-11-02T04:00:00Z"),
                    thumbnailUrl = "http://server.test/images/captures/b.jpg",
                    catCount = 2,
                    mainCatName = "Oyen",
                    locationName = "Labtek V",
                    catIds = listOf(Uuid.parse("2c5ea4c0-4067-11e9-8bad-9b1deb4d3b7d")),
                    mainTier = RevealTier.MATCHED,
                    mainBox = Box(10, 20, 300, 400),
                    firstGuess = null,
                )
            val recording = RecordingEngine(ApiJson.encodeToString(listOf(entry)))

            val result = CollectionApi(recording.client()).history()

            assertGet(recording, "/api/me/captures")
            assertEquals(listOf(entry), result)
        }

    private fun assertGet(
        recording: RecordingEngine,
        path: String,
    ) {
        assertEquals(HttpMethod.Get, recording.request.method)
        assertEquals(path, recording.request.url.encodedPath)
    }
}
