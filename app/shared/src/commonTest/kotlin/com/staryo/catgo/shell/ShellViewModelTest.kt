package com.staryo.catgo.shell

import com.staryo.catgo.common.network.RecordingEngine
import com.staryo.catgo.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.catgo.common.network.createHttpClient
import com.staryo.catgo.common.session.InMemoryTokenStorage
import com.staryo.catgo.common.session.Session
import com.staryo.catgo.common.session.SessionState
import com.staryo.catgo.common.session.TokenStore
import com.staryo.catgo.feature.account.api.AccountApi
import com.staryo.catgo.feature.cat.CatRoute
import com.staryo.catgo.model.player.Player
import com.staryo.catgo.protocol.ApiJson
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
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class ShellViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val playerJson = ApiJson.encodeToString(player)
    private val storage = InMemoryTokenStorage()

    @BeforeTest
    fun useTestMain() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun resetTestMain() {
        Dispatchers.resetMain()
    }

    @Test
    fun startWithoutTokenIsGuest() = runTest {
        val viewModel = startShell(RecordingEngine())
        runCurrent()

        assertEquals(SessionState.Guest, viewModel.state.value)
    }

    @Test
    fun startWithValidTokenIsSignedIn() = runTest {
        val viewModel = startShell(RecordingEngine(playerJson), storedToken = "access-1")

        assertEquals(SessionState.SignedIn(player), viewModel.state.first { it != SessionState.Restoring })
    }

    @Test
    fun startsOnCollection() = runTest {
        val viewModel = startShell(RecordingEngine())

        assertEquals(Tab.Collection, viewModel.selectedTab)
        assertEquals(listOf<Route>(Tab.Collection), viewModel.backStack.toList())
    }

    @Test
    fun selectResetsTheStackToThatTab() = runTest {
        val viewModel = startShell(RecordingEngine())

        viewModel.select(Tab.Map)

        assertEquals(Tab.Map, viewModel.selectedTab)
        assertEquals(listOf<Route>(Tab.Map), viewModel.backStack.toList())
    }

    @Test
    fun openPushesTheRouteOnTopOfTheTab() = runTest {
        val viewModel = startShell(RecordingEngine())
        val catRoute = CatRoute(player.id)

        viewModel.open(catRoute)

        assertEquals(Tab.Collection, viewModel.selectedTab)
        assertEquals(listOf(Tab.Collection, catRoute), viewModel.backStack.toList())
    }

    @Test
    fun selectAfterOpenDropsTheOpenedRoute() = runTest {
        val viewModel = startShell(RecordingEngine())
        viewModel.open(CatRoute(player.id))

        viewModel.select(Tab.Collection)

        assertEquals(listOf<Route>(Tab.Collection), viewModel.backStack.toList())
    }

    @Test
    fun guestNeedsSignInOnlyForAccountTabs() = runTest {
        val viewModel = startShell(RecordingEngine())
        runCurrent()

        assertTrue(viewModel.needsSignIn(Tab.Camera))
        assertTrue(viewModel.needsSignIn(Tab.Profile))
        assertFalse(viewModel.needsSignIn(Tab.Collection))
        assertFalse(viewModel.needsSignIn(Tab.Map))
    }

    @Test
    fun signedInPlayerNeedsSignInNowhere() = runTest {
        val viewModel = startShell(RecordingEngine(playerJson), storedToken = "access-1")
        viewModel.state.first { it != SessionState.Restoring }

        Tab.entries.forEach { assertFalse(viewModel.needsSignIn(it)) }
    }

    @Test
    fun retryAfterOfflineIsSignedIn() = runTest {
        val engine = RecordingEngine(answers = listOf(HttpStatusCode.ServiceUnavailable to "{}", HttpStatusCode.OK to playerJson))
        val viewModel = startShell(engine, storedToken = "access-1")
        assertEquals(SessionState.Offline, viewModel.state.first { it != SessionState.Restoring })

        viewModel.retry()

        assertEquals(SessionState.SignedIn(player), viewModel.state.first { it is SessionState.SignedIn })
    }

    private fun TestScope.startShell(engine: RecordingEngine, storedToken: String? = null): ShellViewModel {
        storedToken?.let(storage::write)
        val tokens = TokenStore(storage)
        val accountApi = AccountApi(createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear))

        return ShellViewModel(Session(accountApi, tokens, backgroundScope))
    }
}
