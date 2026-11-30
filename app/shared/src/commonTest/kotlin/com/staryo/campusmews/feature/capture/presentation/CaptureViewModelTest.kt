package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.common.location.FixedLocationSource
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.TokenSource
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.feature.capture.api.CaptureApi
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import com.staryo.campusmews.feature.capture.sampleCaptureId
import com.staryo.campusmews.feature.capture.sampleSummary
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.response.MapData
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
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
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CaptureViewModelTest {
    private val onCampus = LocationFix.At(GeoLocation(-6.8905, 107.6105))
    private val offCampus = LocationFix.At(GeoLocation(-6.80, 107.60))
    private val photo = byteArrayOf(1, 2, 3)
    private val paths = mutableListOf<String>()
    private val pathsLock = Mutex()
    private val uploadIds = mutableListOf<String>()

    @BeforeTest
    fun useTestMain() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetTestMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun shutterIsLockedUntilTheBoundaryLoads() = runTest {
        val viewModel = startCapture(onCampus)

        assertFalse(viewModel.state.value.canShoot)
        val loaded = viewModel.state.first { it.boundaryLoaded }

        assertNull(loaded.block)
        assertTrue(loaded.canShoot)
    }

    @Test
    fun locationOffBlocksTheShutter() = runTest {
        val viewModel = startCapture(LocationFix.Off)

        val loaded = viewModel.state.first { it.boundaryLoaded && it.block != null }

        assertEquals(ShutterBlock.NoLocation, loaded.block)
        assertFalse(loaded.canShoot)
    }

    @Test
    fun locationOffCampusBlocksTheShutter() = runTest {
        val viewModel = startCapture(offCampus)

        val loaded = viewModel.state.first { it.boundaryLoaded && it.block != null }

        assertIs<ShutterBlock.OutsideCampus>(loaded.block)
    }

    @Test
    fun findingTheLocationBlocksTheShutter() = runTest {
        val viewModel = startCapture(LocationFix.Finding)

        val loaded = viewModel.state.first { it.boundaryLoaded && it.block != null }

        assertEquals(ShutterBlock.FindingLocation, loaded.block)
        assertFalse(loaded.canShoot)
    }

    @Test
    fun blockedShotSendsNothing() = runTest {
        val viewModel = startCapture(offCampus)
        viewModel.state.first { it.boundaryLoaded && it.block != null }

        viewModel.shoot(photo)
        runCurrent()

        assertEquals(CapturePhase.Ready, viewModel.state.value.phase)
        assertFalse(pathsLock.withLock { "/api/captures" in paths })
    }

    @Test
    fun shotUploadsThenReveals() = runTest {
        val viewModel = startCapture(onCampus)
        viewModel.state.first { it.canShoot }

        viewModel.shoot(photo)

        assertIs<CapturePhase.Uploading>(viewModel.state.value.phase)
        val revealing = viewModel.state.first { it.phase is CapturePhase.Revealing }.phase
        assertEquals(sampleSummary(), (revealing as CapturePhase.Revealing).summary)
    }

    @Test
    fun rejectedShotFails() = runTest {
        val viewModel = startCapture(onCampus, captureStatus = HttpStatusCode.UnprocessableEntity)
        viewModel.state.first { it.canShoot }

        viewModel.shoot(photo)

        assertIs<CapturePhase.Failed>(viewModel.state.first { it.phase is CapturePhase.Failed }.phase)
    }

    @Test
    fun photoWithNoCatIsNotProcessedAndNamesItsPlace() = runTest {
        val viewModel = startCapture(
            onCampus,
            captureStatus = HttpStatusCode.UnprocessableEntity,
            captureBody = ApiJson.encodeToString(ApiError(ErrorCode.CAPTURE_NOT_PROCESSED)),
        )
        viewModel.state.first { it.canShoot }

        viewModel.shoot(photo)

        val phase = assertIs<CapturePhase.NotProcessed>(viewModel.state.first { it.phase is CapturePhase.NotProcessed }.phase)
        assertEquals("ITB Campus", phase.placeName)
        assertTrue(phase.upload.photo.contentEquals(photo))
    }

    @Test
    fun finishRevealSendsTheCaptureAndReturnsToReady() = runTest {
        val viewModel = startCapture(onCampus)
        viewModel.state.first { it.canShoot }
        viewModel.shoot(photo)
        viewModel.state.first { it.phase is CapturePhase.Revealing }

        viewModel.finishReveal()

        assertEquals(CapturePhase.Ready, viewModel.state.value.phase)
        assertEquals(sampleCaptureId, viewModel.revealed.first())
    }

    @Test
    fun backToCameraAfterFailureIsReady() = runTest {
        val viewModel = startCapture(onCampus, captureStatus = HttpStatusCode.UnprocessableEntity)
        viewModel.state.first { it.canShoot }
        viewModel.shoot(photo)
        viewModel.state.first { it.phase is CapturePhase.Failed }

        viewModel.backToCamera()

        assertTrue(viewModel.state.value.canShoot)
    }

    @Test
    fun tryAgainResendsTheSamePhotoWithTheSameUploadId() = runTest {
        val viewModel = startCapture(onCampus, failedCaptures = 1)
        viewModel.state.first { it.canShoot }
        viewModel.shoot(photo)
        val failed = viewModel.state.first { it.phase is CapturePhase.Failed }.phase as CapturePhase.Failed

        viewModel.tryAgain()

        viewModel.state.first { it.phase is CapturePhase.Revealing }
        val sent = pathsLock.withLock { uploadIds.toList() }
        assertEquals(listOf(failed.upload.uploadId.toString(), failed.upload.uploadId.toString()), sent)
    }

    @Test
    fun eachShotGetsItsOwnUploadId() = runTest {
        val viewModel = startCapture(onCampus)
        viewModel.state.first { it.canShoot }
        viewModel.shoot(photo)
        viewModel.state.first { it.phase is CapturePhase.Revealing }
        viewModel.finishReveal()
        viewModel.shoot(photo)
        viewModel.state.first { it.phase is CapturePhase.Revealing }

        val sent = pathsLock.withLock { uploadIds.toList() }
        assertEquals(2, sent.toSet().size)
    }

    @Test
    fun retryAfterBoundaryFailureLoadsIt() = runTest {
        val viewModel = startCapture(onCampus, failedBoundaries = 1)
        assertIs<Failure.Rejected>(viewModel.state.first { it.failure != null }.failure)

        viewModel.retry()

        val loaded = viewModel.state.first { it.boundaryLoaded }
        assertNull(loaded.failure)
        assertTrue(loaded.canShoot)
    }

    private fun startCapture(
        location: LocationFix,
        captureStatus: HttpStatusCode = HttpStatusCode.Created,
        captureBody: String = ApiJson.encodeToString(sampleSummary()),
        failedBoundaries: Int = 0,
        failedCaptures: Int = 0,
    ): CaptureViewModel {
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            val uploadId = if (path == "/api/captures") uploadIdOf(request.body.toByteArray().decodeToString()) else null
            val (boundariesSoFar, capturesSoFar) = pathsLock.withLock {
                paths += path
                uploadId?.let { uploadIds += it }
                paths.count { it == "/api/map" } to paths.count { it == "/api/captures" }
            }
            val (status, body) = when {
                path == "/api/captures" && capturesSoFar <= failedCaptures -> HttpStatusCode.ServiceUnavailable to "{}"
                path == "/api/captures" -> captureStatus to captureBody
                boundariesSoFar <= failedBoundaries -> HttpStatusCode.ServiceUnavailable to "{}"
                else -> HttpStatusCode.OK to ApiJson.encodeToString(MapData(CampusBoundary.Default, emptyList()))
            }
            respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        }
        val client = createHttpClient(engine, SERVER_URL, TokenSource { null })

        return CaptureViewModel(CaptureRepository(CaptureApi(client), MapApi(client)), FixedLocationSource(location))
    }

    private fun uploadIdOf(body: String): String =
        body.substringAfter("name=\"uploadId\"").substringAfter("\r\n\r\n").substringBefore("\r\n")
}
