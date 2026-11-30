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
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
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
import kotlin.uuid.Uuid

class SignInViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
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
    fun signInSignsTheSessionIn() = runTest {
        val viewModel = startSignIn(RecordingEngine(signedInJson).engine)

        viewModel.signIn()

        assertEquals(SessionState.SignedIn(player, listOf("google")), session.state.first { it is SessionState.SignedIn })
        assertFalse(viewModel.state.first { !it.busy }.busy)
    }

    @Test
    fun unreachableServerShowsUnreachable() = runTest {
        val viewModel = startSignIn(MockEngine { throw IllegalStateException("connection refused") })

        viewModel.signIn()

        assertEquals(Failure.Unreachable, viewModel.state.first { it.failure != null }.failure)
        assertEquals(SessionState.Restoring, session.state.value)
    }

    private fun TestScope.startSignIn(engine: HttpClientEngine): SignInViewModel {
        val tokens = TokenStore(InMemoryTokenStorage())
        session = Session(AccountApi(createHttpClient(engine, SERVER_URL, tokens, tokens::clear)), tokens, { true }, backgroundScope)

        return SignInViewModel(session)
    }
}
