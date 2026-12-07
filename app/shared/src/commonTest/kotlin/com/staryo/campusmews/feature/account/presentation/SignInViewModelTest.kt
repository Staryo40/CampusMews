package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.network.mockEngine
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.data.ProviderLauncher
import com.staryo.campusmews.feature.account.data.ProviderRedirects
import com.staryo.campusmews.feature.account.data.ProviderRequest
import com.staryo.campusmews.feature.account.data.ProviderResult
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.request.CredentialKind
import com.staryo.campusmews.protocol.request.SignIn
import com.staryo.campusmews.protocol.response.AuthOptions
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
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

class SignInViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val signedInJson = ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-1", Me(player, listOf("mock"))))
    private val paths = mutableListOf<String>()
    private val credentials = mutableListOf<String>()
    private var mock = true
    private var reachable = true
    private var failedSignIns = 0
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
    fun localModeAsksWhoToBeAndSignsNobodyInYet() =
        runTest {
            val viewModel = startSignIn()

            viewModel.signIn(SignInProvider.GitHub)
            assertEquals(SignInProvider.GitHub, viewModel.state.value.busy)

            val asked = viewModel.state.first { it.choosing && it.busy == null }
            assertEquals(player, asked.samplePlayer)
            assertEquals(listOf("/api/auth"), paths)
        }

    @Test
    fun theSamplePlayerSignsInThroughTheTappedProvider() =
        runTest {
            val viewModel = startSignIn()
            viewModel.signIn(SignInProvider.GitHub)
            viewModel.state.first { it.choosing && it.busy == null }

            viewModel.beSamplePlayer()

            assertEquals(SessionState.SignedIn(player, listOf("mock")), session.state.first { it is SessionState.SignedIn })
            assertFalse(viewModel.state.first { it.busy == null }.choosing)
            assertEquals("/api/auth/github", paths.last())
            assertEquals("sample", credentials.single())
        }

    @Test
    fun everyNewPlayerIsADifferentOne() =
        runTest {
            val viewModel = startSignIn()
            repeat(2) {
                viewModel.signIn(SignInProvider.Google)
                viewModel.state.first { it.choosing && it.busy == null }
                viewModel.beNewPlayer()
                viewModel.state.first { !it.choosing && it.busy == null }
            }

            assertEquals(2, credentials.toSet().size)
        }

    @Test
    fun tryingAgainSendsTheSameChoiceWithoutAsking() =
        runTest {
            failedSignIns = 1
            val viewModel = startSignIn()
            viewModel.signIn(SignInProvider.Google)
            viewModel.state.first { it.choosing && it.busy == null }
            viewModel.beNewPlayer()
            assertEquals(SignInProvider.Google, viewModel.failed.first())
            viewModel.state.first { it.busy == null }

            viewModel.tryAgain()

            session.state.first { it is SessionState.SignedIn }
            assertEquals(1, credentials.toSet().size)
            assertEquals(1, paths.count { it == "/api/auth" })
        }

    @Test
    fun unreachableServerFailsTheTappedProvider() =
        runTest {
            reachable = false
            val viewModel = startSignIn()

            viewModel.signIn(SignInProvider.GitHub)

            assertEquals(SignInProvider.GitHub, viewModel.failed.first())
            assertFalse(viewModel.state.first { it.busy == null }.choosing)
        }

    @Test
    fun realGoogleSignsInWithTheTokenTheLauncherGot() =
        runTest {
            mock = false
            val launcher = FakeLauncher(ProviderResult.Credential("id-token", CredentialKind.ID_TOKEN))
            val viewModel = startSignIn().also { it.attach(launcher) }

            viewModel.signIn(SignInProvider.Google)

            session.state.first { it is SessionState.SignedIn }
            assertEquals(listOf("id-token"), credentials)
            val request = launcher.requests.single()
            assertEquals("google-web-id", request.clientId)
            assertEquals("http://server/auth/google/callback", request.callbackUrl)
            assertTrue(request.state.startsWith("test."))
        }

    @Test
    fun aCancelledProviderIsNoFailure() =
        runTest {
            mock = false
            val viewModel = startSignIn().also { it.attach(FakeLauncher(ProviderResult.Cancelled)) }

            viewModel.signIn(SignInProvider.GitHub)
            viewModel.state.first { it.busy == null && "/api/auth" in paths }

            assertTrue(credentials.isEmpty())
            assertFalse(session.state.value is SessionState.SignedIn)
        }

    @Test
    fun withoutTheScreenItFails() =
        runTest {
            mock = false
            val viewModel = startSignIn()
            val launcher = FakeLauncher(ProviderResult.Cancelled)
            viewModel.attach(launcher)
            viewModel.detach(launcher)

            viewModel.signIn(SignInProvider.Google)

            assertEquals(SignInProvider.Google, viewModel.failed.first())
        }

    private class FakeLauncher(
        private val result: ProviderResult,
    ) : ProviderLauncher {
        val requests = mutableListOf<ProviderRequest>()
        override val target: String = "test"

        override suspend fun begin(request: ProviderRequest): ProviderResult = result.also { requests += request }
    }

    private fun TestScope.startSignIn(): SignInViewModel {
        val engine =
            mockEngine { request ->
                if (!reachable) error("connection refused")
                val path = request.url.encodedPath
                paths += path
                if (path !=
                    "/api/auth"
                ) {
                    credentials += ApiJson.decodeFromString<SignIn>(request.body.toByteArray().decodeToString()).credential
                }
                val (status, body) =
                    when {
                        path == "/api/auth" -> HttpStatusCode.OK to ApiJson.encodeToString(options())
                        credentials.size <= failedSignIns -> HttpStatusCode.ServiceUnavailable to "{}"
                        else -> HttpStatusCode.OK to signedInJson
                    }
                respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
            }
        val tokens = TokenStore(InMemoryTokenStorage())
        val api = AccountApi(createHttpClient(engine, SERVER_URL, tokens, tokens::clear))
        session = Session(api, tokens, { true }, backgroundScope)

        return SignInViewModel(session, api, ProviderRedirects(InMemoryTokenStorage(), session, backgroundScope))
    }

    private fun options() =
        if (mock) {
            AuthOptions(true, player)
        } else {
            AuthOptions(false, null, googleClientId = "google-web-id", githubClientId = "github-id", publicUrl = "http://server")
        }
}
