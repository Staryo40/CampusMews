package com.staryo.campusmews.feature.collection.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.feature.collection.data.CollectionRepository
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.player.Player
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
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CollectionViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val cats = listOf(sampleCat(caughtByMe = true))
    private val history = listOf(
        CaptureHistoryEntry(
            captureId = Uuid.parse("3e1f2a4b-5c6d-4e7f-8a9b-0c1d2e3f4a5b"),
            takenAt = Instant.parse("2026-11-01T03:00:00Z"),
            thumbnailUrl = "http://server.test/images/captures/a.jpg",
            catCount = 1,
            mainCatName = "Oyen",
            locationName = "Labtek V",
            catIds = listOf(Uuid.parse("2c5ea4c0-4067-11e9-8bad-9b1deb4d3b7d")),
            firstGuessName = null,
        ),
    )
    private val paths = mutableListOf<String>()
    private val pathsLock = Mutex()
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
    fun guestLoadsCatsWithoutHistory() = runTest {
        val viewModel = startCollection(storedToken = null)

        val loaded = viewModel.state.first { it.cats.isNotEmpty() }

        assertFalse(loaded.signedIn)
        assertEquals(cats, loaded.cats)
        assertTrue(loaded.history.isEmpty())
        assertFalse("/api/me/captures" in paths)
    }

    @Test
    fun signedInPlayerLoadsCatsAndHistory() = runTest {
        val viewModel = startCollection(storedToken = "access-1")

        val loaded = viewModel.state.first { it.cats.isNotEmpty() && !it.loading }

        assertTrue(loaded.signedIn)
        assertEquals(cats, loaded.cats)
        assertEquals(history, loaded.history)
    }

    @Test
    fun failedLoadSetsFailure() = runTest {
        val viewModel = startCollection(storedToken = null, catsStatus = HttpStatusCode.InternalServerError)

        val failed = viewModel.state.first { it.failure != null }

        assertIs<Failure.Rejected>(failed.failure)
        assertFalse(failed.loading)
    }

    @Test
    fun signOutReloadsCatsAsGuest() = runTest {
        val viewModel = startCollection(storedToken = "access-1")
        viewModel.state.first { it.history.isNotEmpty() && !it.loading }

        session.signOut()

        val reloaded = viewModel.state.first { !it.signedIn && it.cats.isNotEmpty() && !it.loading }
        assertTrue(reloaded.history.isEmpty())
        assertEquals(2, paths.count { it == "/api/cats" })
    }

    private suspend fun TestScope.startCollection(
        storedToken: String?,
        catsStatus: HttpStatusCode = HttpStatusCode.OK,
    ): CollectionViewModel {
        val storage = InMemoryTokenStorage()
        storedToken?.let(storage::write)
        
        val tokens = TokenStore(storage)
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            pathsLock.withLock { paths += path }
            val (status, body) = when (path) {
                "/api/me" -> HttpStatusCode.OK to ApiJson.encodeToString(player)
                "/api/me/captures" -> HttpStatusCode.OK to ApiJson.encodeToString(history)
                else -> catsStatus to ApiJson.encodeToString(cats)
            }
            respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        }
        val client = createHttpClient(engine, SERVER_URL, tokens, tokens::clear)
        
        session = Session(AccountApi(client), tokens, { true }, backgroundScope)
        session.restore()

        return CollectionViewModel(CollectionRepository(CatApi(client), CollectionApi(client)), session)
    }
}
