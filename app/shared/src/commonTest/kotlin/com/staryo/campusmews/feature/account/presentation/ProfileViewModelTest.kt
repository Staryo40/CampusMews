package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.account.sampleEntry
import com.staryo.campusmews.feature.account.sampleStats
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.request.SetUsername
import com.staryo.campusmews.protocol.response.SignInResponse
import com.staryo.campusmews.rule.username.UsernameFormatProblem
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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

class ProfileViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val otherPlayer = Player(Uuid.parse("6ba7b810-9dad-11d1-80b4-00c04fd430c8"), "Kitty", null)
    private val stats = sampleStats(catsMet = 4, photosThisWeek = 9)
    private val otherStats = sampleStats(catsMet = 1, photosThisWeek = 2)
    private val gary = sampleCat(caughtByMe = true)
    private val history = listOf(sampleEntry(1, "2026-11-25T05:00:00Z", gary.id), sampleEntry(2, "2026-11-24T05:00:00Z"))
    private var historyStatus = HttpStatusCode.OK
    private val requests = mutableListOf<HttpRequestData>()
    private val requestsLock = Mutex()
    private lateinit var session: Session

    @BeforeTest
    fun useTestMain() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetTestMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun showsThePlayerStatsAndHistory() = runTest {
        val viewModel = startProfile()

        val loaded = viewModel.state.first { it.stats != null }

        assertEquals(player, loaded.player)
        assertEquals(stats, loaded.stats)
        assertEquals(history, loaded.history)
        assertEquals(listOf(gary), loaded.cats)
    }

    @Test
    fun pickingACatNarrowsTheHistoryAndNullShowsItAll() = runTest {
        val viewModel = startProfile()
        viewModel.state.first { it.stats != null && !it.loading }

        viewModel.showPhotosOf(gary.id)
        assertEquals(listOf(history[0]), viewModel.state.value.shown)
        viewModel.showPhotosOf(null)

        assertEquals(history, viewModel.state.value.shown)
    }

    @Test
    fun aFilterWhoseCatHasNoPhotosLeftShowsEverything() = runTest {
        val viewModel = startProfile()
        viewModel.state.first { it.stats != null && !it.loading }

        viewModel.showPhotosOf(otherPlayer.id)

        assertEquals(history, viewModel.state.value.shown)
    }

    @Test
    fun failedLoadSetsItsFailureAndRefreshRecovers() = runTest {
        historyStatus = HttpStatusCode.InternalServerError
        val viewModel = startProfile()
        val failed = viewModel.state.first { it.loadFailure != null }
        assertFalse(failed.loading)
        historyStatus = HttpStatusCode.OK

        viewModel.refresh()

        assertEquals(history, viewModel.state.first { it.history != null }.history)
    }

    @Test
    fun comingBackReloadsWhileShowingWhatItHad() = runTest {
        val viewModel = startProfile()
        viewModel.state.first { it.stats != null && !it.loading }

        viewModel.onShown()

        assertTrue(viewModel.state.value.loading)
        assertEquals(history, viewModel.state.value.history)
        viewModel.state.first { !it.loading }
        assertEquals(2, requests.count { it.url.encodedPath == "/api/me/captures" })
    }

    @Test
    fun renameUpdatesThePlayerWithTheCleanedUpName() = runTest {
        val renamed = player.copy(username = "Staryo Cat")
        val viewModel = startProfile()
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.rename("  Staryo   Cat ")

        assertEquals(renamed, viewModel.state.first { it.player == renamed }.player)
        val sent = ApiJson.decodeFromString<SetUsername>(requests.last().body.toByteArray().decodeToString())
        assertEquals(SetUsername("Staryo Cat"), sent)
    }

    @Test
    fun badNameIsAProblemAndNothingIsSent() = runTest {
        val viewModel = startProfile()
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.rename("ab")

        assertEquals(UsernameFormatProblem.TOO_SHORT, viewModel.state.value.problem)
        assertTrue(requests.none { it.url.encodedPath == "/api/me/username" })
    }

    @Test
    fun cancelledDeleteHidesTheConfirmation() = runTest {
        val viewModel = startProfile()
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.askDelete()
        assertTrue(viewModel.state.value.confirmingDelete)
        viewModel.cancelDelete()

        assertFalse(viewModel.state.value.confirmingDelete)
    }

    @Test
    fun confirmedDeleteSignsOut() = runTest {
        val viewModel = startProfile()
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.askDelete()
        viewModel.confirmDelete()

        assertEquals(SessionState.Guest, session.state.first { it == SessionState.Guest })
        assertFalse(viewModel.state.value.confirmingDelete)
    }

    @Test
    fun signOutMakesTheSessionGuest() = runTest {
        val viewModel = startProfile()
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.signOut()

        assertEquals(SessionState.Guest, session.state.first { it == SessionState.Guest })
    }

    @Test
    fun statsReloadWhenAnotherPlayerSignsIn() = runTest {
        val viewModel = startProfile()
        viewModel.state.first { it.stats == stats && !it.busy }

        session.signOut()
        session.signIn("google", "mock")

        val reloaded = viewModel.state.first { it.stats == otherStats }
        assertEquals(otherPlayer, reloaded.player)
    }

    private fun fakeServer(request: HttpRequestData): Pair<HttpStatusCode, String> {
        val path = request.url.encodedPath
        val second = request.headers[HttpHeaders.Authorization] == "Bearer access-2"
        
        return when (path) {
            "/api/me" -> HttpStatusCode.OK to if (request.method == HttpMethod.Delete) "{}" else ApiJson.encodeToString(Me(player, listOf("google")))
            "/api/me/username" -> HttpStatusCode.OK to ApiJson.encodeToString(player.copy(username = "Staryo Cat"))
            "/api/auth/google" -> HttpStatusCode.OK to ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-2", Me(otherPlayer, listOf("google"))))
            "/api/me/stats" -> HttpStatusCode.OK to ApiJson.encodeToString(if (second) otherStats else stats)
            "/api/me/captures" -> historyStatus to ApiJson.encodeToString(history)
            "/api/me/collection" -> HttpStatusCode.OK to ApiJson.encodeToString(listOf(gary))
            else -> HttpStatusCode.NotFound to "{}"
        }
    }

    private suspend fun TestScope.startProfile(): ProfileViewModel {
        val storage = InMemoryTokenStorage()
        storage.write("access-1")
        val tokens = TokenStore(storage)
        val engine = MockEngine { request ->
            requestsLock.withLock { requests += request }
            val (status, body) = fakeServer(request)
            respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        }
        val client = createHttpClient(engine, SERVER_URL, tokens, tokens::clear)
        val accountApi = AccountApi(client)
        session = Session(accountApi, tokens, { true }, backgroundScope)
        session.restore()

        return ProfileViewModel(AccountRepository(accountApi, CollectionApi(client), session), session)
    }
}
