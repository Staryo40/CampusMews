package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.network.mockEngine
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.account.sampleEntry
import com.staryo.campusmews.feature.account.sampleStats
import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.feature.map.data.MapRepository
import com.staryo.campusmews.feature.map.presentation.sampleMap
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.request.SetUsername
import com.staryo.campusmews.protocol.response.SignInResponse
import com.staryo.campusmews.rule.username.UsernameFormatProblem
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CompletableDeferred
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
    private var renameAnswer = HttpStatusCode.OK to ApiJson.encodeToString(player.copy(username = "Staryo Cat"))
    private var deleteAnswer = HttpStatusCode.NoContent to ""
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
    fun showsThePlayerStatsAndHistory() =
        runTest {
            val viewModel = startProfile()

            val loaded = viewModel.state.first { it.stats != null }

            assertEquals(player, loaded.player)
            assertEquals(listOf("google"), loaded.providers)
            assertEquals(stats, loaded.stats)
            assertEquals(history, loaded.history)
            assertEquals(listOf(gary), loaded.cats)
        }

    @Test
    fun pickingACatNarrowsTheHistoryAndNullShowsItAll() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.showPhotosOf(gary.id)
            assertEquals(listOf(history[0]), viewModel.state.value.shown)
            viewModel.showPhotosOf(null)

            assertEquals(history, viewModel.state.value.shown)
        }

    @Test
    fun aFilterWhoseCatHasNoPhotosLeftShowsEverything() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.showPhotosOf(otherPlayer.id)

            assertEquals(history, viewModel.state.value.shown)
        }

    @Test
    fun failedLoadSetsItsFailureAndRefreshRecovers() =
        runTest {
            historyStatus = HttpStatusCode.InternalServerError
            val viewModel = startProfile()
            val failed = viewModel.state.first { it.loadFailure != null }
            assertFalse(failed.loading)
            historyStatus = HttpStatusCode.OK

            viewModel.refresh()

            assertEquals(history, viewModel.state.first { it.history != null }.history)
        }

    @Test
    fun comingBackReloadsWhileShowingWhatItHad() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.onShown()

            assertTrue(viewModel.state.value.loading)
            assertEquals(history, viewModel.state.value.history)
            viewModel.state.first { !it.loading }
            assertEquals(2, requests.count { it.url.encodedPath == "/api/me/captures" })
        }

    @Test
    fun renameUpdatesThePlayerWithTheCleanedUpName() =
        runTest {
            val renamed = player.copy(username = "Staryo Cat")
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.rename("  Staryo   Cat ")

            assertEquals(renamed, viewModel.state.first { it.player == renamed }.player)
            val sent =
                ApiJson.decodeFromString<SetUsername>(
                    requests
                        .last()
                        .body
                        .toByteArray()
                        .decodeToString(),
                )
            assertEquals(SetUsername("Staryo Cat"), sent)
        }

    @Test
    fun badNameIsAProblemAndNothingIsSent() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.rename("ab")

            assertEquals(UsernameFormatProblem.TOO_SHORT, viewModel.state.value.problem)
            assertTrue(requests.none { it.url.encodedPath == "/api/me/username" })
        }

    @Test
    fun aTakenNameSaysWhichOne() =
        runTest {
            renameAnswer = HttpStatusCode.Conflict to ApiJson.encodeToString(ApiError(ErrorCode.USERNAME_TAKEN))
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.rename("Hayam Wuruk")

            val taken = viewModel.state.first { it.nameTaken != null }
            assertEquals("Hayam Wuruk", taken.nameTaken)
            assertFalse(taken.notSaved)
        }

    @Test
    fun aNameThatCouldntBeSentIsNotSaved() =
        runTest {
            renameAnswer = HttpStatusCode.InternalServerError to "{}"
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.rename("Hayam Wuruk")

            assertEquals(player, viewModel.state.first { it.notSaved && !it.saving }.player)
        }

    @Test
    fun savingTheSameNameSendsNothing() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }
            var saved = false

            viewModel.rename(player.username) { saved = true }

            assertTrue(saved)
            assertTrue(requests.none { it.url.encodedPath == "/api/me/username" })
        }

    @Test
    fun anUnreadablePictureKeepsTheOldOne() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.setAvatar(null)

            assertTrue(viewModel.state.value.pictureFailed)
            assertEquals(player, viewModel.state.value.player)
        }

    @Test
    fun deletingSignsOutAndLeaves() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }
            val left = CompletableDeferred<Unit>()

            viewModel.deleteAccount(withPhotos = true) { left.complete(Unit) }

            left.await()
            assertEquals(SessionState.Guest, session.state.value)
            assertEquals("delete", requests.last { it.method == HttpMethod.Delete }.url.parameters["photos"])
        }

    @Test
    fun aFailedDeleteKeepsYouSignedIn() =
        runTest {
            deleteAnswer = HttpStatusCode.InternalServerError to "{}"
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.deleteAccount(withPhotos = false)

            assertFalse(viewModel.state.first { it.deleteFailed }.deleting)
            assertTrue(session.state.value is SessionState.SignedIn)
        }

    @Test
    fun anAccountAlreadyGoneCountsAsDeleted() =
        runTest {
            deleteAnswer = HttpStatusCode.NotFound to ApiJson.encodeToString(ApiError(ErrorCode.NOT_FOUND))
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }
            val left = CompletableDeferred<Unit>()

            viewModel.deleteAccount(withPhotos = false) { left.complete(Unit) }

            left.await()
            assertEquals(SessionState.Guest, session.state.value)
        }

    @Test
    fun signOutMakesTheSessionGuest() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats != null && !it.loading }

            viewModel.signOut()

            assertEquals(SessionState.Guest, session.state.first { it == SessionState.Guest })
        }

    @Test
    fun statsReloadWhenAnotherPlayerSignsIn() =
        runTest {
            val viewModel = startProfile()
            viewModel.state.first { it.stats == stats && !it.loading }

            session.signOut()
            session.signIn("google", "mock")

            val reloaded = viewModel.state.first { it.stats == otherStats }
            assertEquals(otherPlayer, reloaded.player)
        }

    @Test
    fun theMapsZonesLoadOnlyWhenAskedFor() =
        runTest {
            val viewModel = startProfile()
            val loaded = viewModel.state.first { it.stats != null && !it.loading }
            assertTrue(loaded.zones.isEmpty())

            viewModel.loadZones()

            assertEquals(sampleMap.zones, viewModel.state.first { it.zones.isNotEmpty() }.zones)
        }

    private fun fakeServer(request: HttpRequestData): Pair<HttpStatusCode, String> {
        val path = request.url.encodedPath
        val second = request.headers[HttpHeaders.Authorization] == "Bearer access-2"

        return when (path) {
            "/api/me" -> {
                if (request.method ==
                    HttpMethod.Delete
                ) {
                    deleteAnswer
                } else {
                    HttpStatusCode.OK to ApiJson.encodeToString(Me(player, listOf("google")))
                }
            }

            "/api/me/username" -> {
                renameAnswer
            }

            "/api/auth/google" -> {
                HttpStatusCode.OK to
                    ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-2", Me(otherPlayer, listOf("google"))))
            }

            "/api/me/stats" -> {
                HttpStatusCode.OK to ApiJson.encodeToString(if (second) otherStats else stats)
            }

            "/api/me/captures" -> {
                historyStatus to ApiJson.encodeToString(history)
            }

            "/api/map" -> {
                HttpStatusCode.OK to ApiJson.encodeToString(sampleMap)
            }

            "/api/me/collection" -> {
                HttpStatusCode.OK to ApiJson.encodeToString(listOf(gary))
            }

            else -> {
                HttpStatusCode.NotFound to "{}"
            }
        }
    }

    private suspend fun TestScope.startProfile(): ProfileViewModel {
        val storage = InMemoryTokenStorage()
        storage.write("access-1")
        val tokens = TokenStore(storage)
        val engine =
            mockEngine { request ->
                requestsLock.withLock { requests += request }
                val (status, body) = fakeServer(request)
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            }
        val client = createHttpClient(engine, SERVER_URL, tokens, tokens::clear)
        val accountApi = AccountApi(client)
        session = Session(accountApi, tokens, { true }, backgroundScope)
        session.restore()

        return ProfileViewModel(
            AccountRepository(accountApi, CollectionApi(client), session),
            MapRepository(MapApi(client), CatApi(client)),
            session,
        )
    }
}
