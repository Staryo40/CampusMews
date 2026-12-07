package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.network.mockEngine
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.account.sampleEntry
import com.staryo.campusmews.feature.capture.api.CaptureApi
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.engine.mock.respond
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class DeletePhotoViewModelTest {
    private val belang = sampleCat(caughtByMe = true).copy(id = Uuid.fromLongs(2, 1), displayName = "Belang")
    private val abu = sampleCat(caughtByMe = true).copy(id = Uuid.fromLongs(2, 2), displayName = "Abu")
    private val photo = sampleEntry(1, "2026-11-25T05:00:00Z", belang.id, abu.id)
    private val history = listOf(photo, sampleEntry(2, "2026-11-24T05:00:00Z", abu.id))
    private var historyStatus = HttpStatusCode.OK
    private var deleteAnswer = HttpStatusCode.NoContent to ""

    @BeforeTest
    fun useTestMain() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetTestMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun askingNamesTheCatsThatLeaveAndStay() =
        runTest {
            val viewModel = startDelete()

            viewModel.ask(photo.captureId)

            val asked = viewModel.state.first { it.captureId != null && !it.checking }
            assertEquals(listOf("Belang"), asked.leaving)
            assertEquals(listOf("Abu"), asked.staying)
        }

    @Test
    fun aFailedCheckStillLetsThePhotoGo() =
        runTest {
            historyStatus = HttpStatusCode.ServiceUnavailable
            val viewModel = startDelete()

            viewModel.ask(photo.captureId)
            viewModel.state.first { it.captureId != null && !it.checking }

            assertTrue(viewModel.deleted())
        }

    @Test
    fun aPhotoAlreadyGoneCountsAsDeleted() =
        runTest {
            deleteAnswer = HttpStatusCode.NotFound to ApiJson.encodeToString(ApiError(ErrorCode.NOT_FOUND))
            val viewModel = startDelete()

            viewModel.ask(photo.captureId)
            viewModel.state.first { it.captureId != null && !it.checking }

            assertTrue(viewModel.deleted())
        }

    @Test
    fun failedDeleteSaysSoAndTryingAgainWorks() =
        runTest {
            deleteAnswer = HttpStatusCode.ServiceUnavailable to "{}"
            val viewModel = startDelete()
            viewModel.ask(photo.captureId)
            viewModel.state.first { it.captureId != null && !it.checking }

            viewModel.delete()
            val failed = viewModel.state.first { it.failed }
            assertFalse(failed.deleting)
            deleteAnswer = HttpStatusCode.NoContent to ""

            assertTrue(viewModel.deleted())
        }

    @Test
    fun askingAgainClearsTheEarlierFailure() =
        runTest {
            deleteAnswer = HttpStatusCode.ServiceUnavailable to "{}"
            val viewModel = startDelete()
            viewModel.ask(photo.captureId)
            viewModel.state.first { it.captureId != null && !it.checking }
            viewModel.delete()
            viewModel.state.first { it.failed }

            viewModel.ask(photo.captureId)

            assertFalse(viewModel.state.value.failed)
        }

    private suspend fun DeletePhotoViewModel.deleted(): Boolean {
        val done = CompletableDeferred<Boolean>()
        delete { done.complete(true) }

        return done.await()
    }

    private fun TestScope.startDelete(): DeletePhotoViewModel {
        val engine =
            mockEngine { request ->
                val (status, body) =
                    when {
                        request.method == HttpMethod.Delete -> deleteAnswer
                        request.url.encodedPath == "/api/me/captures" -> historyStatus to ApiJson.encodeToString(history)
                        request.url.encodedPath == "/api/me/collection" -> HttpStatusCode.OK to ApiJson.encodeToString(listOf(belang, abu))
                        else -> HttpStatusCode.NotFound to "{}"
                    }
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            }
        val tokens = TokenStore(InMemoryTokenStorage())
        val client = createHttpClient(engine, SERVER_URL, tokens)
        val accountApi = AccountApi(client)
        val session = Session(accountApi, tokens, { true }, backgroundScope)

        return DeletePhotoViewModel(
            CaptureRepository(CaptureApi(client), MapApi(client), accountApi),
            AccountRepository(accountApi, CollectionApi(client), session),
            session,
        )
    }
}
