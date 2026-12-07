package com.staryo.campusmews.feature.collection.presentation

import com.staryo.campusmews.common.location.FixedLocationSource
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.network.mockEngine
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.cat.api.CatApi
import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.feature.collection.data.CollectionRepository
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.response.MapData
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
import kotlin.uuid.Uuid

class CollectionViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val cats = listOf(sampleCat(caughtByMe = true))
    private val zone =
        Zone(
            Uuid.random(),
            "Labtek V",
            listOf(GeoLocation(-6.891, 107.610), GeoLocation(-6.891, 107.611), GeoLocation(-6.890, 107.611), GeoLocation(-6.890, 107.610)),
            3,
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
    fun guestLoadsCats() =
        runTest {
            val viewModel = startCollection(storedToken = null)

            val loaded = viewModel.state.first { it.cats.isNotEmpty() && !it.loading }

            assertFalse(loaded.signedIn)
            assertEquals(cats, loaded.cats)
        }

    @Test
    fun signedInPlayerLoadsCats() =
        runTest {
            val viewModel = startCollection(storedToken = "access-1")

            val loaded = viewModel.state.first { it.signedIn && it.cats.isNotEmpty() && !it.loading }

            assertEquals(cats, loaded.cats)
        }

    @Test
    fun zonesLoadAndYourZoneFollowsYourLocation() =
        runTest {
            val viewModel = startCollection(storedToken = null)

            val loaded = viewModel.state.first { it.zones.isNotEmpty() && it.yourZone != null }

            assertEquals("Labtek V", loaded.yourZone)
        }

    @Test
    fun choicesChangeTheState() =
        runTest {
            val viewModel = startCollection(storedToken = "access-1")
            viewModel.state.first { it.cats.isNotEmpty() && !it.loading }

            viewModel.selectMode(CollectionMode.All)
            viewModel.toggleOnlyNotMet()
            viewModel.applyZones(setOf("Labtek V", "CC Barat"))
            viewModel.removeZone("CC Barat")
            viewModel.selectView(CollectionView.ByPlace)

            val state = viewModel.state.value
            assertEquals(CollectionMode.All, state.mode)
            assertTrue(state.onlyNotMet)
            assertEquals(setOf("Labtek V"), state.ticked)
            assertEquals(CollectionView.ByPlace, state.view)
        }

    @Test
    fun comingBackReloadsTheCatsAndKeepsTheFilters() =
        runTest {
            val viewModel = startCollection(storedToken = "access-1")
            viewModel.state.first { it.signedIn && it.cats.isNotEmpty() && !it.loading }
            viewModel.applyZones(setOf("Labtek V"))

            viewModel.onShown()

            val shown = viewModel.state.value
            assertTrue(shown.loading)
            assertEquals(cats, shown.cats)
            assertEquals(setOf("Labtek V"), shown.ticked)
            viewModel.state.first { !it.loading }
            assertEquals(2, paths.count { it == "/api/cats" })
        }

    @Test
    fun showingItTheFirstTimeLoadsNothingExtra() =
        runTest {
            val viewModel = startCollection(storedToken = "access-1")

            viewModel.onShown()

            viewModel.state.first { it.signedIn && it.cats.isNotEmpty() && !it.loading }
            assertEquals(1, paths.count { it == "/api/cats" })
        }

    @Test
    fun failedLoadSetsFailure() =
        runTest {
            val viewModel = startCollection(storedToken = null, catsStatus = HttpStatusCode.InternalServerError)

            val failed = viewModel.state.first { it.failure != null }

            assertIs<Failure.Rejected>(failed.failure)
            assertFalse(failed.loading)
        }

    @Test
    fun signOutReloadsCatsAsGuest() =
        runTest {
            val viewModel = startCollection(storedToken = "access-1")
            viewModel.state.first { it.signedIn && it.cats.isNotEmpty() && !it.loading }

            session.signOut()

            viewModel.state.first { !it.signedIn && it.cats.isNotEmpty() && !it.loading }
            assertEquals(2, paths.count { it == "/api/cats" })
        }

    private suspend fun TestScope.startCollection(
        storedToken: String?,
        catsStatus: HttpStatusCode = HttpStatusCode.OK,
    ): CollectionViewModel {
        val storage = InMemoryTokenStorage()
        storedToken?.let(storage::write)

        val tokens = TokenStore(storage)
        val engine =
            mockEngine { request ->
                val path = request.url.encodedPath
                pathsLock.withLock { paths += path }
                val (status, body) =
                    when (path) {
                        "/api/me" -> HttpStatusCode.OK to ApiJson.encodeToString(Me(player, listOf("google")))
                        "/api/map" -> HttpStatusCode.OK to ApiJson.encodeToString(MapData(CampusBoundary.Default, listOf(zone)))
                        else -> catsStatus to ApiJson.encodeToString(cats)
                    }
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            }
        val client = createHttpClient(engine, SERVER_URL, tokens, tokens::clear)

        session = Session(AccountApi(client), tokens, { true }, backgroundScope)
        session.restore()

        return CollectionViewModel(
            CollectionRepository(CatApi(client), MapApi(client)),
            session,
            FixedLocationSource(LocationFix.At(GeoLocation(-6.8905, 107.6105))),
        )
    }
}
