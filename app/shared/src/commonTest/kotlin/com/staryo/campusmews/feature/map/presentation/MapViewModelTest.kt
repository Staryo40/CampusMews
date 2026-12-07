package com.staryo.campusmews.feature.map.presentation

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
import com.staryo.campusmews.feature.map.api.MapApi
import com.staryo.campusmews.feature.map.data.MapRepository
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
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
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class MapViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val cats = listOf(sampleCat(caughtByMe = true))
    private val onCampus = GeoLocation(-6.8905, 107.6105)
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
    fun firstLoadGetsMapDataAndCats() =
        runTest {
            val viewModel = startMap(storedToken = "access-1")

            val loaded = viewModel.state.first { it.cats.isNotEmpty() && !it.loading }

            assertTrue(loaded.signedIn)
            assertEquals(sampleMap, loaded.map)
            assertEquals(cats, loaded.cats)
        }

    @Test
    fun viewerChangeReloadsOnlyCatsAndTurnsNotMetOnlyOff() =
        runTest {
            val viewModel = startMap(storedToken = "access-1")
            viewModel.state.first { it.signedIn && it.cats.isNotEmpty() && !it.loading }
            viewModel.toggleOnlyNotMet()

            session.signOut()

            val reloaded = viewModel.state.first { !it.signedIn && it.cats.isNotEmpty() && !it.loading }
            assertFalse(reloaded.onlyNotMet)
            assertEquals(sampleMap, reloaded.map)
            assertEquals(1, paths.count { it == "/api/map" })
            assertEquals(2, paths.count { it == "/api/cats" })
        }

    @Test
    fun loadedZonesGetATintEach() =
        runTest {
            val viewModel = startMap(storedToken = null)

            val loaded = viewModel.state.first { it.map != null && !it.loading }

            assertEquals(sampleMap.zones.map { it.id }.toSet(), loaded.zoneTints.keys)
        }

    @Test
    fun yourLocationGivesTheDotAndYourZone() =
        runTest {
            val viewModel = startMap(storedToken = null)

            val located = viewModel.state.first { it.yourZone != null }

            assertEquals(onCampus, located.player)
            assertEquals("Labtek V", located.yourZone)
        }

    @Test
    fun noLocationMeansNoDot() =
        runTest {
            val viewModel = startMap(storedToken = null, fix = LocationFix.Off)

            val loaded = viewModel.state.first { it.map != null && !it.loading }

            assertNull(loaded.player)
            assertNull(loaded.yourZone)
        }

    @Test
    fun clearFiltersDropsTheHuntFilterAndTheZones() =
        runTest {
            val viewModel = startMap(storedToken = "access-1")
            viewModel.state.first { it.signedIn && it.cats.isNotEmpty() && !it.loading }
            viewModel.toggleOnlyNotMet()
            viewModel.applyZones(setOf("Labtek V"))

            viewModel.clearFilters()

            assertFalse(viewModel.state.value.onlyNotMet)
            assertTrue(
                viewModel.state.value.ticked
                    .isEmpty(),
            )
        }

    @Test
    fun toggleBordersShowsAndHidesThem() =
        runTest {
            val viewModel = startMap(storedToken = null)
            viewModel.state.first { it.map != null && !it.loading }

            viewModel.toggleBorders()
            assertTrue(viewModel.state.value.showBorders)
            viewModel.toggleBorders()

            assertFalse(viewModel.state.value.showBorders)
        }

    @Test
    fun focusingAZoneShowsAllItsCatsAndItsBordersOnce() =
        runTest {
            val viewModel = startMap(storedToken = null)
            viewModel.state.first { it.map != null && !it.loading }
            viewModel.selectMode(MapMode.Mine)
            viewModel.toggleOnlyNotMet()

            viewModel.focusOn("Labtek V")

            val focused = viewModel.state.value
            assertEquals(MapMode.All, focused.mode)
            assertFalse(focused.onlyNotMet)
            assertEquals(setOf("Labtek V"), focused.ticked)
            assertTrue(focused.showBorders)
            assertEquals("Labtek V", focused.focus)
            viewModel.onFocusShown()
            assertEquals(null, viewModel.state.value.focus)
        }

    @Test
    fun comingBackReloadsTheCatsAndKeepsTheFilters() =
        runTest {
            val viewModel = startMap(storedToken = "access-1")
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
            val viewModel = startMap(storedToken = "access-1")

            viewModel.onShown()

            viewModel.state.first { it.signedIn && it.cats.isNotEmpty() && !it.loading }
            assertEquals(1, paths.count { it == "/api/cats" })
        }

    @Test
    fun failedLoadSetsFailure() =
        runTest {
            val viewModel = startMap(storedToken = null, catsStatus = HttpStatusCode.InternalServerError)

            val failed = viewModel.state.first { it.failure != null }

            assertIs<Failure.Rejected>(failed.failure)
            assertFalse(failed.loading)
        }

    private suspend fun TestScope.startMap(
        storedToken: String?,
        catsStatus: HttpStatusCode = HttpStatusCode.OK,
        fix: LocationFix = LocationFix.At(onCampus),
    ): MapViewModel {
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
                        "/api/map" -> HttpStatusCode.OK to ApiJson.encodeToString(sampleMap)
                        else -> catsStatus to ApiJson.encodeToString(cats)
                    }
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            }
        val client = createHttpClient(engine, SERVER_URL, tokens, tokens::clear)
        session = Session(AccountApi(client), tokens, { true }, backgroundScope)
        session.restore()

        return MapViewModel(
            MapRepository(MapApi(client), CatApi(client)),
            session,
            FixedLocationSource(fix),
            StandardTestDispatcher(testScheduler),
        )
    }
}
