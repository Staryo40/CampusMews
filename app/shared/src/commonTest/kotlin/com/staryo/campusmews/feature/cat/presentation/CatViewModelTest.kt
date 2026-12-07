package com.staryo.campusmews.feature.cat.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.recordingEngine
import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.feature.cat.api.sampleCatId
import com.staryo.campusmews.feature.cat.data.CatRepository
import com.staryo.campusmews.model.cat.CatDetail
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
import kotlin.test.assertIs
import kotlin.test.assertNull

class CatViewModelTest {
    private val detail = CatDetail(sampleCat(caughtByMe = true), photos = emptyList())
    private val detailJson = ApiJson.encodeToString(detail)

    @BeforeTest
    fun useTestMain() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetTestMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsTheCatOnStart() =
        runTest {
            val engine = recordingEngine(detailJson)
            val viewModel = startCat(engine)

            val loaded = viewModel.state.first { it.detail != null }

            assertEquals(detail, loaded.detail)
            assertEquals("/api/cats/$sampleCatId", engine.request.url.encodedPath)
        }

    @Test
    fun failedLoadSetsFailure() =
        runTest {
            val viewModel = startCat(recordingEngine(status = HttpStatusCode.NotFound))

            val failed = viewModel.state.first { it.failure != null }

            assertIs<Failure.Rejected>(failed.failure)
            assertNull(failed.detail)
        }

    @Test
    fun refreshAfterFailureLoadsTheCat() =
        runTest {
            val engine = recordingEngine(answers = listOf(HttpStatusCode.ServiceUnavailable to "{}", HttpStatusCode.OK to detailJson))
            val viewModel = startCat(engine)
            viewModel.state.first { it.failure != null }

            viewModel.refresh()

            val loaded = viewModel.state.first { it.detail != null }
            assertEquals(detail, loaded.detail)
            assertNull(loaded.failure)
        }

    private fun startCat(engine: RecordingEngine): CatViewModel = CatViewModel(sampleCatId, CatRepository(CatApi(engine.client())))
}
