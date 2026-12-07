package com.staryo.campusmews.shell.presentation

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.network.recordingEngine
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.cat.CatFrom
import com.staryo.campusmews.feature.cat.CatRoute
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.response.SignInResponse
import com.staryo.campusmews.shell.Route
import com.staryo.campusmews.shell.Tab
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class ShellViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val playerJson = ApiJson.encodeToString(Me(player, listOf("google")))
    private val storage = InMemoryTokenStorage()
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
    fun startWithoutTokenIsGuest() =
        runTest {
            val viewModel = startShell(recordingEngine())
            runCurrent()

            assertEquals(SessionState.Guest, viewModel.state.value)
        }

    @Test
    fun startWithValidTokenIsSignedIn() =
        runTest {
            val viewModel = startShell(recordingEngine(playerJson), storedToken = "access-1")

            assertEquals(SessionState.SignedIn(player, listOf("google")), viewModel.state.first { it != SessionState.Restoring })
        }

    @Test
    fun startsOnCollection() =
        runTest {
            val viewModel = startShell(recordingEngine())

            assertEquals(Tab.Collection, viewModel.selectedTab)
            assertEquals(listOf<Route>(Tab.Collection), viewModel.backStack.toList())
        }

    @Test
    fun selectResetsTheStackToThatTab() =
        runTest {
            val viewModel = startShell(recordingEngine())

            viewModel.select(Tab.Map)

            assertEquals(Tab.Map, viewModel.selectedTab)
            assertEquals(listOf<Route>(Tab.Map), viewModel.backStack.toList())
        }

    @Test
    fun openingAZoneSelectsTheMapAndCarriesItOnce() =
        runTest {
            val viewModel = startShell(recordingEngine())

            viewModel.openZone("Labtek V")

            assertEquals(Tab.Map, viewModel.selectedTab)
            assertEquals("Labtek V", viewModel.focusZone)
            viewModel.onZoneFocused()
            assertEquals(null, viewModel.focusZone)
        }

    @Test
    fun openPushesTheRouteOnTopOfTheTab() =
        runTest {
            val viewModel = startShell(recordingEngine())
            val catRoute = CatRoute(player.id, CatFrom.Collection)

            viewModel.open(catRoute)

            assertEquals(Tab.Collection, viewModel.selectedTab)
            assertEquals(listOf(Tab.Collection, catRoute), viewModel.backStack.toList())
        }

    @Test
    fun selectAfterOpenDropsTheOpenedRoute() =
        runTest {
            val viewModel = startShell(recordingEngine())
            viewModel.open(CatRoute(player.id, CatFrom.Collection))

            viewModel.select(Tab.Collection)

            assertEquals(listOf<Route>(Tab.Collection), viewModel.backStack.toList())
        }

    @Test
    fun leavingATabParksItUntilYouComeBack() =
        runTest {
            val viewModel = startShell(recordingEngine())

            viewModel.select(Tab.Map)
            assertEquals(listOf(Tab.Collection), viewModel.parkedTabs.toList())
            viewModel.select(Tab.Profile)
            assertEquals(listOf(Tab.Collection, Tab.Map), viewModel.parkedTabs.toList())
            viewModel.select(Tab.Collection)

            assertEquals(listOf(Tab.Map, Tab.Profile), viewModel.parkedTabs.toList())
        }

    @Test
    fun theCameraIsNeverParked() =
        runTest {
            val viewModel = startShell(recordingEngine())

            viewModel.select(Tab.Camera)
            viewModel.select(Tab.Map)

            assertEquals(listOf(Tab.Collection), viewModel.parkedTabs.toList())
        }

    @Test
    fun selectingTheSameTabParksNothing() =
        runTest {
            val viewModel = startShell(recordingEngine())
            viewModel.open(CatRoute(player.id, CatFrom.Collection))

            viewModel.select(Tab.Collection)

            assertTrue(viewModel.parkedTabs.isEmpty())
        }

    @Test
    fun guestNeedsSignInOnlyForAccountTabs() =
        runTest {
            val viewModel = startShell(recordingEngine())
            runCurrent()

            assertTrue(viewModel.needsSignIn(Tab.Camera))
            assertTrue(viewModel.needsSignIn(Tab.Profile))
            assertFalse(viewModel.needsSignIn(Tab.Collection))
            assertFalse(viewModel.needsSignIn(Tab.Map))
        }

    @Test
    fun signedInPlayerNeedsSignInNowhere() =
        runTest {
            val viewModel = startShell(recordingEngine(playerJson), storedToken = "access-1")
            viewModel.state.first { it != SessionState.Restoring }

            for (tab in Tab.entries) {
                assertFalse(viewModel.needsSignIn(tab))
            }
        }

    @Test
    fun retryAfterUnreachableIsSignedIn() =
        runTest {
            val engine = recordingEngine(answers = listOf(HttpStatusCode.ServiceUnavailable to "{}", HttpStatusCode.OK to playerJson))
            val viewModel = startShell(engine, storedToken = "access-1")
            assertEquals(SessionState.Unreachable, viewModel.state.first { it != SessionState.Restoring })

            viewModel.retry()

            assertEquals(SessionState.SignedIn(player, listOf("google")), viewModel.state.first { it is SessionState.SignedIn })
        }

    @Test
    fun aGuestOpensTheAppOnTheCover() =
        runTest {
            val viewModel = startShell(recordingEngine())
            runCurrent()

            assertEquals(Tab.Collection, viewModel.cover)
        }

    @Test
    fun aSignedInPlayerOpensTheAppWithoutTheCover() =
        runTest {
            val viewModel = startShell(recordingEngine(playerJson), storedToken = "access-1")
            viewModel.state.first { it is SessionState.SignedIn }
            runCurrent()

            assertNull(viewModel.cover)
        }

    @Test
    fun theCoverOpensOverTheTabYouAreOn() =
        runTest {
            val viewModel = startShell(recordingEngine())
            viewModel.select(Tab.Camera)

            viewModel.openCover()

            assertEquals(Tab.Camera, viewModel.cover)
            viewModel.closeCover()
            assertNull(viewModel.cover)
        }

    @Test
    fun signingInClosesTheCover() =
        runTest {
            val signedIn = ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-1", Me(player, listOf("google"))))
            val viewModel = startShell(recordingEngine(answers = listOf(HttpStatusCode.OK to signedIn)))
            viewModel.state.first { it == SessionState.Guest }
            viewModel.openCover()

            session.signIn("google", "mock")
            runCurrent()

            assertNull(viewModel.cover)
        }

    private fun TestScope.startShell(
        engine: RecordingEngine,
        storedToken: String? = null,
    ): ShellViewModel {
        storedToken?.let(storage::write)
        val tokens = TokenStore(storage)
        val accountApi = AccountApi(createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear))

        session = Session(accountApi, tokens, { true }, backgroundScope)

        return ShellViewModel(session)
    }
}
