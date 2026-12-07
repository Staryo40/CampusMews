package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.common.location.FixedLocationSource
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.network.mockEngine
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.capture.api.CaptureApi
import com.staryo.campusmews.feature.capture.data.CameraPrefs
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import com.staryo.campusmews.feature.capture.data.DemoPhoto
import com.staryo.campusmews.feature.capture.sampleCaptureId
import com.staryo.campusmews.feature.capture.sampleSummary
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.response.AuthOptions
import com.staryo.campusmews.protocol.response.MapData
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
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
import kotlin.uuid.Uuid

class CaptureViewModelTest {
    private val onCampus = LocationFix.At(GeoLocation(-6.8905, 107.6105))
    private val offCampus = LocationFix.At(GeoLocation(-6.80, 107.60))
    private val photo = byteArrayOf(1, 2, 3)
    private val paths = mutableListOf<String>()
    private val pathsLock = Mutex()
    private val uploadIds = mutableListOf<String>()
    private val sentLatitudes = mutableListOf<String>()
    private val prefs = MemoryCameraPrefs()
    private val tokens = TokenStore(InMemoryTokenStorage())
    private lateinit var session: Session
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)

    @BeforeTest
    fun useTestMain() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetTestMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun shutterOnCampusIsReadyBeforeTheServerAnswers() =
        runTest {
            val viewModel = startCapture(onCampus)

            assertNull(viewModel.state.value.block)
            assertTrue(viewModel.state.value.canShoot)
        }

    @Test
    fun shutterElsewhereIsBlockedBeforeTheServerAnswers() =
        runTest {
            val viewModel = startCapture(offCampus)

            assertIs<ShutterBlock.OutsideCampus>(viewModel.state.value.block)
            assertTrue(viewModel.state.value.showsBlockedPage)
        }

    @Test
    fun theCameraWorksWithoutTheZones() =
        runTest {
            val viewModel = startCapture(onCampus, failedZones = 1)
            runCurrent()

            viewModel.shoot(photo)

            assertIs<CapturePhase.Revealing>(viewModel.state.first { it.phase is CapturePhase.Revealing }.phase)
        }

    @Test
    fun locationOffBlocksTheShutter() =
        runTest {
            val viewModel = startCapture(LocationFix.Off)

            val loaded = viewModel.state.first { it.block != null }

            assertEquals(ShutterBlock.NoLocation, loaded.block)
            assertFalse(loaded.canShoot)
        }

    @Test
    fun locationOffCampusBlocksTheShutter() =
        runTest {
            val viewModel = startCapture(offCampus)

            val loaded = viewModel.state.first { it.block != null }

            assertIs<ShutterBlock.OutsideCampus>(loaded.block)
        }

    @Test
    fun findingTheLocationBlocksTheShutter() =
        runTest {
            val viewModel = startCapture(LocationFix.Finding)

            val loaded = viewModel.state.first { it.block != null }

            assertEquals(ShutterBlock.FindingLocation, loaded.block)
            assertFalse(loaded.canShoot)
        }

    @Test
    fun aFuzzyFixKeepsTheCameraOpenWithTheShutterOff() =
        runTest {
            val viewModel = startCapture(LocationFix.Fuzzy(GeoLocation(-6.8905, 107.6105)))

            val loaded = viewModel.state.first { it.block != null }

            assertEquals(ShutterBlock.FuzzyLocation, loaded.block)
            assertFalse(loaded.canShoot)
            assertFalse(loaded.showsBlockedPage)
        }

    @Test
    fun blockedShotSendsNothing() =
        runTest {
            val viewModel = startCapture(offCampus)
            viewModel.state.first { it.block != null }

            viewModel.shoot(photo)
            runCurrent()

            assertEquals(CapturePhase.Ready, viewModel.state.value.phase)
            assertFalse(pathsLock.withLock { "/api/captures" in paths })
        }

    @Test
    fun shotUploadsThenReveals() =
        runTest {
            val viewModel = startCapture(onCampus)
            viewModel.state.first { it.canShoot }

            viewModel.shoot(photo)

            assertIs<CapturePhase.Uploading>(viewModel.state.value.phase)
            val revealing = viewModel.state.first { it.phase is CapturePhase.Revealing }.phase
            assertEquals(sampleSummary(), (revealing as CapturePhase.Revealing).summary)
        }

    @Test
    fun rejectedShotFails() =
        runTest {
            val viewModel = startCapture(onCampus, captureStatus = HttpStatusCode.UnprocessableEntity)
            viewModel.state.first { it.canShoot }

            viewModel.shoot(photo)

            assertIs<CapturePhase.Failed>(viewModel.state.first { it.phase is CapturePhase.Failed }.phase)
        }

    @Test
    fun photoWithNoCatIsNotProcessedAndNamesItsPlace() =
        runTest {
            val viewModel =
                startCapture(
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
    fun finishRevealSendsTheCaptureAndKeepsTheReveal() =
        runTest {
            val viewModel = startCapture(onCampus)
            viewModel.state.first { it.canShoot }
            viewModel.shoot(photo)
            viewModel.state.first { it.phase is CapturePhase.Revealing }

            viewModel.finishReveal()

            assertTrue(viewModel.state.value.phase is CapturePhase.Revealing)
            assertEquals(sampleCaptureId, viewModel.revealed.first())
        }

    @Test
    fun leavingAfterTheRevealReturnsToReady() =
        runTest {
            val viewModel = startCapture(onCampus)
            viewModel.state.first { it.canShoot }
            viewModel.shoot(photo)
            viewModel.state.first { it.phase is CapturePhase.Revealing }
            viewModel.finishReveal()

            viewModel.leaveReveal()

            assertEquals(CapturePhase.Ready, viewModel.state.value.phase)
        }

    @Test
    fun leavingMidRevealKeepsTheReveal() =
        runTest {
            val viewModel = startCapture(onCampus)
            viewModel.state.first { it.canShoot }
            viewModel.shoot(photo)
            viewModel.state.first { it.phase is CapturePhase.Revealing }

            viewModel.leaveReveal()

            assertTrue(viewModel.state.value.phase is CapturePhase.Revealing)
        }

    @Test
    fun backToCameraAfterFailureIsReady() =
        runTest {
            val viewModel = startCapture(onCampus, captureStatus = HttpStatusCode.UnprocessableEntity)
            viewModel.state.first { it.canShoot }
            viewModel.shoot(photo)
            viewModel.state.first { it.phase is CapturePhase.Failed }

            viewModel.backToCamera()

            assertTrue(viewModel.state.value.canShoot)
        }

    @Test
    fun tryAgainResendsTheSamePhotoWithTheSameUploadId() =
        runTest {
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
    fun eachShotGetsItsOwnUploadId() =
        runTest {
            val viewModel = startCapture(onCampus)
            viewModel.state.first { it.canShoot }
            viewModel.shoot(photo)
            viewModel.state.first { it.phase is CapturePhase.Revealing }
            viewModel.finishReveal()
            viewModel.leaveReveal()
            viewModel.shoot(photo)
            viewModel.state.first { it.phase is CapturePhase.Revealing }

            val sent = pathsLock.withLock { uploadIds.toList() }
            assertEquals(2, sent.toSet().size)
        }

    @Test
    fun demoPhotoGoesWithItsOwnLocationEvenFromOffCampus() =
        runTest {
            val viewModel = startCapture(offCampus)
            viewModel.state.first { it.block != null }

            viewModel.shootDemo(DemoPhoto(photo, GeoLocation(-6.8920472, 107.6119583)))

            viewModel.state.first { it.phase is CapturePhase.Revealing }
            assertEquals(listOf("-6.8920472"), pathsLock.withLock { sentLatitudes.toList() })
        }

    @Test
    fun revealedShotBecomesTheLastPhoto() =
        runTest {
            val viewModel = startCapture(onCampus)
            viewModel.state.first { it.canShoot }

            viewModel.shoot(photo)

            val revealing = viewModel.state.first { it.phase is CapturePhase.Revealing }
            assertEquals(sampleCaptureId, revealing.lastShot?.captureId)
            assertTrue(revealing.lastShot!!.photo.contentEquals(photo))
        }

    @Test
    fun detectionModeStartsAsBoxesAndCyclesAndIsRemembered() =
        runTest {
            val viewModel = startCapture(onCampus)
            assertEquals(DetectionMode.Boxes, viewModel.state.value.detectionMode)

            viewModel.cycleDetectionMode()

            assertEquals(DetectionMode.BoxesAndScore, viewModel.state.value.detectionMode)
            assertEquals("BoxesAndScore", prefs.mode)
            assertEquals(DetectionMode.BoxesAndScore, startCapture(onCampus).state.value.detectionMode)
        }

    @Test
    fun flashCyclesAutoOnOff() =
        runTest {
            val viewModel = startCapture(onCampus)

            val seen =
                List(3) {
                    viewModel.cycleFlash()
                    viewModel.state.value.flash
                }

            assertEquals(listOf(FlashMode.On, FlashMode.Off, FlashMode.Auto), seen)
        }

    @Test
    fun openingTheCameraOutsideShowsTheBlockedPage() =
        runTest {
            val viewModel = startCapture(offCampus)

            val loaded = viewModel.state.first { it.block != null }

            assertTrue(loaded.showsBlockedPage)
        }

    @Test
    fun walkingOutWithTheCameraOpenKeepsItWithTheShutterOff() =
        runTest {
            val location = MovingLocationSource(onCampus)
            val viewModel = startCapture(onCampus, locationSource = location)
            viewModel.state.first { it.canShoot }

            location.location.value = offCampus

            val walkedOut = viewModel.state.first { it.block != null }
            assertFalse(walkedOut.showsBlockedPage)
            assertFalse(walkedOut.canShoot)
        }

    @Test
    fun demoPhotosAreOnWithAMockServer() =
        runTest {
            val viewModel = startCapture(onCampus)

            assertEquals(true, viewModel.state.first { it.demoPhotos != null }.demoPhotos)
        }

    @Test
    fun demoPhotosAreOffWithARealServer() =
        runTest {
            val viewModel = startCapture(onCampus, mockServer = false)

            assertEquals(false, viewModel.state.first { it.demoPhotos != null }.demoPhotos)
        }

    @Test
    fun quickAnswerStillWaitsBeforeTheReveal() =
        runTest {
            val viewModel = startCapture(onCampus)
            viewModel.state.first { it.canShoot }
            val shotAt = testScheduler.currentTime
            viewModel.shoot(photo)

            advanceTimeBy(1_400)
            runCurrent()
            assertIs<CapturePhase.Uploading>(viewModel.state.value.phase)
            viewModel.state.first { it.phase is CapturePhase.Revealing }

            assertTrue(testScheduler.currentTime - shotAt >= 1_500)
        }

    @Test
    fun failureShowsWithoutTheRevealWait() =
        runTest {
            val viewModel = startCapture(onCampus, captureStatus = HttpStatusCode.UnprocessableEntity)
            viewModel.state.first { it.canShoot }
            val shotAt = testScheduler.currentTime
            viewModel.shoot(photo)

            viewModel.state.first { it.phase is CapturePhase.Failed }

            assertTrue(testScheduler.currentTime - shotAt < 1_500)
        }

    @Test
    fun waitingTurnsSlowAfterEightSeconds() =
        runTest {
            val server = CompletableDeferred<Unit>()
            val viewModel = startCapture(onCampus, heldCaptures = server)
            viewModel.state.first { it.canShoot }
            viewModel.shoot(photo)

            advanceTimeBy(7_000)
            runCurrent()
            val early = assertIs<CapturePhase.Uploading>(viewModel.state.value.phase)
            advanceTimeBy(2_000)
            runCurrent()
            val late = assertIs<CapturePhase.Uploading>(viewModel.state.value.phase)
            server.complete(Unit)

            assertFalse(early.slow)
            assertTrue(late.slow)
            viewModel.state.first { it.phase is CapturePhase.Revealing }
        }

    @Test
    fun photoSentWhileOfflineFailsAsOffline() =
        runTest {
            val viewModel = startCapture(onCampus, offlineCaptures = 1, online = false)
            viewModel.state.first { it.canShoot }

            viewModel.shoot(photo)

            val failed = viewModel.state.first { it.phase is CapturePhase.Failed }.phase as CapturePhase.Failed
            assertEquals(SendFailure.Offline, failed.reason)
        }

    @Test
    fun photoRefusedByTheServerFailsAsRejected() =
        runTest {
            val viewModel = startCapture(onCampus, failedCaptures = 1, failedCaptureStatus = HttpStatusCode.PayloadTooLarge)
            viewModel.state.first { it.canShoot }

            viewModel.shoot(photo)

            val failed = viewModel.state.first { it.phase is CapturePhase.Failed }.phase as CapturePhase.Failed
            assertEquals(SendFailure.Rejected, failed.reason)
        }

    @Test
    fun signedOutPhotoResendsItselfAfterSignIn() =
        runTest {
            val viewModel = startCapture(onCampus, failedCaptures = 1, failedCaptureStatus = HttpStatusCode.Unauthorized)
            viewModel.state.first { it.canShoot }
            viewModel.shoot(photo)
            val failed = viewModel.state.first { it.phase is CapturePhase.Failed }.phase as CapturePhase.Failed
            assertEquals(SendFailure.SignedOut, failed.reason)

            tokens.save("access-2")
            session.restore()

            viewModel.state.first { it.phase is CapturePhase.Revealing }
            val sent = pathsLock.withLock { uploadIds.toList() }
            assertEquals(listOf(failed.upload.uploadId.toString(), failed.upload.uploadId.toString()), sent)
        }

    private fun TestScope.startCapture(
        location: LocationFix,
        captureStatus: HttpStatusCode = HttpStatusCode.Created,
        captureBody: String = ApiJson.encodeToString(sampleSummary()),
        failedZones: Int = 0,
        failedCaptures: Int = 0,
        locationSource: LocationSource? = null,
        failedCaptureStatus: HttpStatusCode = HttpStatusCode.ServiceUnavailable,
        offlineCaptures: Int = 0,
        online: Boolean = true,
        heldCaptures: CompletableDeferred<Unit>? = null,
        mockServer: Boolean = true,
    ): CaptureViewModel {
        val engine =
            mockEngine { request ->
                val path = request.url.encodedPath
                val sent = if (path == "/api/captures") request.body.toByteArray().decodeToString() else null
                val (mapsSoFar, capturesSoFar) =
                    pathsLock.withLock {
                        paths += path
                        sent?.let {
                            uploadIds += fieldOf(it, "uploadId")
                            sentLatitudes += fieldOf(it, "lat")
                        }
                        paths.count { it == "/api/map" } to paths.count { it == "/api/captures" }
                    }
                if (path == "/api/captures") heldCaptures?.await()
                if (path == "/api/captures" && capturesSoFar <= offlineCaptures) error("no network")
                val (status, body) =
                    when {
                        path == "/api/me" -> {
                            HttpStatusCode.OK to ApiJson.encodeToString(Me(player, listOf("google")))
                        }

                        path == "/api/auth" -> {
                            HttpStatusCode.OK to
                                ApiJson.encodeToString(AuthOptions(mock = mockServer, samplePlayer = null))
                        }

                        path == "/api/captures" && capturesSoFar <= failedCaptures -> {
                            failedCaptureStatus to "{}"
                        }

                        path == "/api/captures" -> {
                            captureStatus to captureBody
                        }

                        mapsSoFar <= failedZones -> {
                            HttpStatusCode.ServiceUnavailable to "{}"
                        }

                        else -> {
                            HttpStatusCode.OK to ApiJson.encodeToString(MapData(CampusBoundary.Default, emptyList()))
                        }
                    }
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            }
        val client = createHttpClient(engine, SERVER_URL, tokens, tokens::clear)
        session = Session(AccountApi(client), tokens, { online }, backgroundScope)

        return CaptureViewModel(
            CaptureRepository(CaptureApi(client), MapApi(client), AccountApi(client)),
            locationSource ?: FixedLocationSource(location),
            prefs,
            session,
            { online },
        )
    }

    private fun fieldOf(
        body: String,
        name: String,
    ): String = body.substringAfter("name=\"$name\"").substringAfter("\r\n\r\n").substringBefore("\r\n")

    private class MemoryCameraPrefs(
        var mode: String? = null,
    ) : CameraPrefs {
        override fun readDetectionMode(): String? = mode

        override fun writeDetectionMode(mode: String) {
            this.mode = mode
        }
    }

    private class MovingLocationSource(
        start: LocationFix,
    ) : LocationSource {
        override val location = MutableStateFlow(start)
    }
}
