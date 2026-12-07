package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.recordingEngine
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.capture.api.CaptureApi
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import com.staryo.campusmews.feature.capture.sampleCaptureId
import com.staryo.campusmews.feature.capture.sampleSummary
import com.staryo.campusmews.feature.capture.suspectedReveal
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.protocol.ApiJson
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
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

class CaptureSummaryViewModelTest {
    @BeforeTest
    fun useTestMain() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetTestMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsTheCaptureOnStart() =
        runTest {
            val engine = recordingEngine(ApiJson.encodeToString(sampleSummary()))
            val viewModel = startSummary(engine)

            val loaded = viewModel.state.first { it.summary != null }

            assertEquals(sampleSummary(), loaded.summary)
            assertEquals("/api/captures/$sampleCaptureId", engine.request.url.encodedPath)
        }

    @Test
    fun failedLoadSetsFailure() =
        runTest {
            val viewModel = startSummary(recordingEngine(status = HttpStatusCode.NotFound))

            val failed = viewModel.state.first { it.failure != null }

            assertIs<Failure.Rejected>(failed.failure)
            assertNull(failed.summary)
        }

    @Test
    fun selectMainMakesThatCatTheMainOne() =
        runTest {
            val viewModel = startSummary(recordingEngine(ApiJson.encodeToString(sampleSummary())))
            viewModel.state.first { it.summary != null && !it.loading }

            viewModel.selectMain(suspectedReveal.cat.id)

            assertEquals(suspectedReveal, viewModel.state.value.main)
        }

    @Test
    fun wholePhotoIsSelectedUntilACatIsPicked() =
        runTest {
            val viewModel = startSummary(recordingEngine(ApiJson.encodeToString(sampleSummary())))
            viewModel.state.first { it.summary != null && !it.loading }

            viewModel.selectWholePhoto()
            val whole = viewModel.state.value.wholePhoto
            viewModel.selectMain(suspectedReveal.cat.id)

            assertTrue(whole)
            assertFalse(viewModel.state.value.wholePhoto)
        }

    private fun startSummary(engine: RecordingEngine): CaptureSummaryViewModel {
        val client = engine.client()

        return CaptureSummaryViewModel(sampleCaptureId, CaptureRepository(CaptureApi(client), MapApi(client), AccountApi(client)))
    }
}
