package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.account.sampleStats
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.request.SetUsername
import com.staryo.campusmews.protocol.response.SignInResponse
import com.staryo.campusmews.rule.username.UsernameFormatProblem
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
    private val stats = sampleStats(catsMet = 4, photosThisWeek = 9)
    private val otherStats = sampleStats(catsMet = 1, photosThisWeek = 2)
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
        val otherSignIn = ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-2", Me(otherPlayer, listOf("google"))))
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
        HttpStatusCode.OK to ApiJson.encodeToString(Me(player, listOf("google"))),
        HttpStatusCode.OK to ApiJson.encodeToString(stats),
    )

    private suspend fun TestScope.startProfile(engine: RecordingEngine): ProfileViewModel {
        val storage = InMemoryTokenStorage()
        storage.write("access-1")
        val tokens = TokenStore(storage)
        val client = createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear)
        val accountApi = AccountApi(client)
        session = Session(accountApi, tokens, { true }, backgroundScope)
        session.restore()

        return ProfileViewModel(AccountRepository(accountApi, CollectionApi(client), session), session)
    }
}
