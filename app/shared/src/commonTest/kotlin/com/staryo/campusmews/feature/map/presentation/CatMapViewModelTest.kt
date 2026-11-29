package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.TokenSource
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.feature.cat.api.sampleCatId
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.feature.map.data.MapRepository
import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.model.cat.CatPhoto
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.protocol.ApiJson
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CatMapViewModelTest {
    private val photo = CatPhoto(
        captureId = Uuid.parse("3e1f2a4b-5c6d-4e7f-8a9b-0c1d2e3f4a5b"),
        imageUrl = "http://server.test/images/captures/a.jpg",
        takenAt = Instant.parse("2026-11-01T03:00:00Z"),
        location = GeoLocation(-6.8905, 107.6105),
        locationName = "Labtek V",
        takenBy = null,
    )
    private val detail = CatDetail(sampleCat(caughtByMe = true), listOf(photo))
    private val paths = mutableListOf<String>()
    private val pathsLock = Mutex()

    @BeforeTest
    fun useTestMain() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetTestMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsMapDataAndTheCat() = runTest {
        val viewModel = startCatMap()

        val loaded = viewModel.state.first { it.detail != null }

        assertEquals(sampleMap, loaded.map)
        assertEquals(detail, loaded.detail)
    }

    @Test
    fun selectPhotoMarksItSelected() = runTest {
        val viewModel = startCatMap()
        
        viewModel.state.first { it.detail != null && !it.loading }
        viewModel.selectPhoto(photo.captureId)
        
        assertEquals(photo.captureId, viewModel.state.value.selectedPhoto)
    }

    @Test
    fun refreshAfterFailureLoadsTheCat() = runTest {
        val viewModel = startCatMap(failedDetails = 1)
        viewModel.state.first { it.failure != null }

        viewModel.refresh()

        val loaded = viewModel.state.first { it.detail != null }
        assertEquals(detail, loaded.detail)
        assertNull(loaded.failure)
    }

    @Test
    fun refreshAfterLoadKeepsTheMapData() = runTest {
        val viewModel = startCatMap()
        viewModel.state.first { it.detail != null && !it.loading }

        viewModel.refresh()

        viewModel.state.first { !it.loading }
        assertEquals(1, paths.count { it == "/api/map" })
        assertEquals(2, paths.count { it == "/api/cats/$sampleCatId" })
    }

    private fun startCatMap(failedDetails: Int = 0): CatMapViewModel {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            val detailsSoFar = pathsLock.withLock {
                paths += path
                paths.count { it == "/api/cats/$sampleCatId" }
            }
            val (status, body) = when {
                path == "/api/map" -> HttpStatusCode.OK to ApiJson.encodeToString(sampleMap)
                detailsSoFar <= failedDetails -> HttpStatusCode.ServiceUnavailable to "{}"
                else -> HttpStatusCode.OK to ApiJson.encodeToString(detail)
            }
            respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        }
        val client = createHttpClient(engine, SERVER_URL, TokenSource { null })

        return CatMapViewModel(sampleCatId, MapRepository(MapApi(client), CatApi(client)))
    }
}
