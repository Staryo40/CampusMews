package com.staryo.catgo.feature.account.presentation

import com.staryo.catgo.common.network.RecordingEngine
import com.staryo.catgo.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.catgo.common.network.createHttpClient
import com.staryo.catgo.common.session.InMemoryTokenStorage
import com.staryo.catgo.common.session.Session
import com.staryo.catgo.common.session.SessionState
import com.staryo.catgo.common.session.TokenStore
import com.staryo.catgo.feature.account.api.AccountApi
import com.staryo.catgo.feature.account.data.AccountRepository
import com.staryo.catgo.feature.collection.api.CollectionApi
import com.staryo.catgo.model.player.Player
import com.staryo.catgo.model.player.PlayerStats
import com.staryo.catgo.protocol.ApiJson
import com.staryo.catgo.protocol.request.SetUsername
import com.staryo.catgo.protocol.response.SignInResponse
import com.staryo.catgo.rule.username.UsernameFormatProblem
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpStatusCode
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

class ProfileViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val otherPlayer = Player(Uuid.parse("6ba7b810-9dad-11d1-80b4-00c04fd430c8"), "Kitty", null)
    private val stats = PlayerStats(catsCaught = 4, captures = 9)
    private val otherStats = PlayerStats(catsCaught = 1, captures = 2)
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
    fun showsThePlayerAndLoadsStats() = runTest {
        val viewModel = startProfile(RecordingEngine(answers = signedInAnswers()))

        val loaded = viewModel.state.first { it.stats != null }

        assertEquals(player, loaded.player)
        assertEquals(stats, loaded.stats)
    }

    @Test
    fun renameUpdatesThePlayerWithTheCleanedUpName() = runTest {
        val renamed = player.copy(username = "Staryo Cat")
        val engine = RecordingEngine(answers = signedInAnswers() + (HttpStatusCode.OK to ApiJson.encodeToString(renamed)))
        val viewModel = startProfile(engine)
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.rename("  Staryo   Cat ")

        assertEquals(renamed, viewModel.state.first { it.player == renamed }.player)
        val sent = ApiJson.decodeFromString<SetUsername>(engine.requests.last().body.toByteArray().decodeToString())
        assertEquals(SetUsername("Staryo Cat"), sent)
    }

    @Test
    fun badNameIsAProblemAndNothingIsSent() = runTest {
        val engine = RecordingEngine(answers = signedInAnswers())
        val viewModel = startProfile(engine)
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.rename("ab")

        assertEquals(UsernameFormatProblem.TOO_SHORT, viewModel.state.value.problem)
        assertEquals(2, engine.requests.size)
    }

    @Test
    fun cancelledDeleteHidesTheConfirmation() = runTest {
        val viewModel = startProfile(RecordingEngine(answers = signedInAnswers()))
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.askDelete()
        assertTrue(viewModel.state.value.confirmingDelete)
        viewModel.cancelDelete()

        assertFalse(viewModel.state.value.confirmingDelete)
    }

    @Test
    fun confirmedDeleteSignsOut() = runTest {
        val viewModel = startProfile(RecordingEngine(answers = signedInAnswers() + (HttpStatusCode.OK to "{}")))
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.askDelete()
        viewModel.confirmDelete()

        assertEquals(SessionState.Guest, session.state.first { it == SessionState.Guest })
        assertFalse(viewModel.state.value.confirmingDelete)
    }

    @Test
    fun signOutMakesTheSessionGuest() = runTest {
        val viewModel = startProfile(RecordingEngine(answers = signedInAnswers()))
        viewModel.state.first { it.stats != null && !it.busy }

        viewModel.signOut()

        assertEquals(SessionState.Guest, session.state.first { it == SessionState.Guest })
    }

    @Test
    fun statsReloadWhenAnotherPlayerSignsIn() = runTest {
        val otherSignIn = ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-2", otherPlayer))
        val engine = RecordingEngine(
            answers = signedInAnswers() + listOf(
                HttpStatusCode.OK to otherSignIn,
                HttpStatusCode.OK to ApiJson.encodeToString(otherStats),
            ),
        )
        val viewModel = startProfile(engine)
        viewModel.state.first { it.stats == stats && !it.busy }

        session.signOut()
        session.signIn("google", "mock")

        val reloaded = viewModel.state.first { it.stats == otherStats }
        assertEquals(otherPlayer, reloaded.player)
    }

    private fun signedInAnswers() = listOf(
        HttpStatusCode.OK to ApiJson.encodeToString(player),
        HttpStatusCode.OK to ApiJson.encodeToString(stats),
    )

    private suspend fun TestScope.startProfile(engine: RecordingEngine): ProfileViewModel {
        val storage = InMemoryTokenStorage()
        storage.write("access-1")
        val tokens = TokenStore(storage)
        val client = createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear)
        val accountApi = AccountApi(client)
        session = Session(accountApi, tokens, backgroundScope)
        session.restore()

        return ProfileViewModel(AccountRepository(accountApi, CollectionApi(client), session), session)
    }
}
