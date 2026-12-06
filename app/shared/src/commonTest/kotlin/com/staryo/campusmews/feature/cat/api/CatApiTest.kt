package com.staryo.campusmews.feature.cat.api

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.model.cat.CatPhoto
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CatApiTest {
    @Test
    fun summariesGetsEveryCat() =
        runTest {
            val cats = listOf(sampleCat())
            val recording = RecordingEngine(ApiJson.encodeToString(cats))

            val result = CatApi(recording.client()).summaries()

            assertEquals(HttpMethod.Get, recording.request.method)
            assertEquals("/api/cats", recording.request.url.encodedPath)
            assertEquals(cats, result)
        }

    @Test
    fun detailGetsOneCatWithItsPhotos() =
        runTest {
            val photo =
                CatPhoto(
                    captureId = Uuid.parse("1b4e28ba-2fa1-11d2-883f-0016d3cca427"),
                    imageUrl = "http://server.test/images/captures/b.jpg",
                    takenAt = Instant.parse("2026-11-02T04:00:00Z"),
                    location = GeoLocation(-6.8910, 107.6100),
                    locationName = "Labtek V",
                    takenBy = Player(Uuid.parse("6a1b2c3d-4e5f-4a6b-8c7d-9e0f1a2b3c4d"), "Gajah Mada", null),
                )
            val detail = CatDetail(sampleCat(caughtByMe = true), listOf(photo))
            val recording = RecordingEngine(ApiJson.encodeToString(detail))

            val result = CatApi(recording.client()).detail(sampleCatId)

            assertEquals(HttpMethod.Get, recording.request.method)
            assertEquals("/api/cats/$sampleCatId", recording.request.url.encodedPath)
            assertEquals(detail, result)
        }
}
