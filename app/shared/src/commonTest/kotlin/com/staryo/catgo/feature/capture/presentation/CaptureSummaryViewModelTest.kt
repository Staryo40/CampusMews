package com.staryo.catgo.feature.capture.presentation

import com.staryo.catgo.common.network.Failure
import com.staryo.catgo.common.network.RecordingEngine
import com.staryo.catgo.feature.capture.api.CaptureApi
import com.staryo.catgo.feature.capture.data.CaptureRepository
import com.staryo.catgo.feature.capture.sampleCaptureId
import com.staryo.catgo.feature.capture.sampleSummary
import com.staryo.catgo.feature.capture.suspectedReveal
import com.staryo.catgo.feature.map.api.MapApi
import com.staryo.catgo.protocol.ApiJson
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
import kotlin.test.assertIs
import kotlin.test.assertNull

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
    fun loadsTheCaptureOnStart() = runTest {
        val engine = RecordingEngine(ApiJson.encodeToString(sampleSummary()))
        val viewModel = startSummary(engine)

        val loaded = viewModel.state.first { it.summary != null }

        assertEquals(sampleSummary(), loaded.summary)
        assertEquals("/api/captures/$sampleCaptureId", engine.request.url.encodedPath)
    }

    @Test
    fun failedLoadSetsFailure() = runTest {
        val viewModel = startSummary(RecordingEngine(status = HttpStatusCode.NotFound))

        val failed = viewModel.state.first { it.failure != null }

        assertIs<Failure.Rejected>(failed.failure)
        assertNull(failed.summary)
    }

    @Test
    fun selectMainMakesThatCatTheMainOne() = runTest {
        val viewModel = startSummary(RecordingEngine(ApiJson.encodeToString(sampleSummary())))
        viewModel.state.first { it.summary != null && !it.loading }

        viewModel.selectMain(suspectedReveal.cat.id)

        assertEquals(suspectedReveal, viewModel.state.value.main)
    }

    private fun startSummary(engine: RecordingEngine): CaptureSummaryViewModel {
        val client = engine.client()

        return CaptureSummaryViewModel(sampleCaptureId, CaptureRepository(CaptureApi(client), MapApi(client)))
    }
}
