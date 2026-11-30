package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.request.CompleteSignup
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
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class UsernameViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val needsUsernameJson = ApiJson.encodeToString<SignInResponse>(SignInResponse.NeedsUsername("signup-1", player.id))
    private val signedInJson = ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-1", Me(player, listOf("google"))))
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
    fun shortNameIsAProblemAndNothingIsSent() = runTest {
        val engine = RecordingEngine(needsUsernameJson)
        val viewModel = startUsernameStep(engine)

        viewModel.change("ab")
        viewModel.submit()

        assertEquals(UsernameFormatProblem.TOO_SHORT, viewModel.state.value.problem)
        assertEquals(1, engine.requests.size)
    }

    @Test
    fun changeClearsTheProblem() = runTest {
        val viewModel = startUsernameStep(RecordingEngine(needsUsernameJson))
        viewModel.change("ab")
        viewModel.submit()

        viewModel.change("abc")

        assertNull(viewModel.state.value.problem)
    }

    @Test
    fun validNameIsSentCleanedUpAndSignsIn() = runTest {
        val engine = RecordingEngine(answers = listOf(HttpStatusCode.OK to needsUsernameJson, HttpStatusCode.OK to signedInJson))
        val viewModel = startUsernameStep(engine)

        viewModel.change("  Staryo   Cat ")
        viewModel.submit()

        assertEquals(SessionState.SignedIn(player, listOf("google")), session.state.first { it is SessionState.SignedIn })
        val sent = ApiJson.decodeFromString<CompleteSignup>(engine.requests.last().body.toByteArray().decodeToString())
        assertEquals(CompleteSignup("signup-1", "Staryo Cat"), sent)
    }

    @Test
    fun takenNameShowsTheServerCode() = runTest {
        val taken = ApiJson.encodeToString(ApiError(ErrorCode.USERNAME_TAKEN))
        val engine = RecordingEngine(answers = listOf(HttpStatusCode.OK to needsUsernameJson, HttpStatusCode.Conflict to taken))
        val viewModel = startUsernameStep(engine)

        viewModel.change("Staryo")
        viewModel.submit()

        assertEquals(Failure.Rejected(ErrorCode.USERNAME_TAKEN), viewModel.state.first { it.failure != null }.failure)
        assertEquals(SessionState.NeedsUsername("signup-1", player.id), session.state.value)
    }

    private suspend fun TestScope.startUsernameStep(engine: RecordingEngine): UsernameViewModel {
        val tokens = TokenStore(InMemoryTokenStorage())
        session = Session(AccountApi(createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear)), tokens, { true }, backgroundScope)
        session.signIn("google", "mock")

        return UsernameViewModel(session)
    }
}
