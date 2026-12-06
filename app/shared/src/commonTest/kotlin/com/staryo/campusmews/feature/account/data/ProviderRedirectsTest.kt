package com.staryo.campusmews.feature.account.data

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.request.CredentialKind
import com.staryo.campusmews.protocol.request.SignIn
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class ProviderRedirectsTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val signedIn =
        HttpStatusCode.OK to ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-1", Me(player, listOf("github"))))
    private val pending = InMemoryTokenStorage()
    private lateinit var session: Session

    @Test
    fun theAwaitedCodeSignsInAsACode() =
        runTest {
            val engine = RecordingEngine(answers = listOf(signedIn))
            val redirects = start(engine)
            val state = redirects.expect(SignInProvider.GitHub, "android")

            assertTrue(redirects.deliver("campusmews://auth/github?provider=github&state=$state&code=abc"))

            session.state.first { it is SessionState.SignedIn }
            assertEquals(
                "/api/auth/github",
                engine.requests
                    .single()
                    .url.encodedPath,
            )
            assertEquals(
                SignIn("abc", CredentialKind.CODE),
                ApiJson.decodeFromString<SignIn>(
                    engine.requests
                        .single()
                        .body
                        .toByteArray()
                        .decodeToString(),
                ),
            )
        }

    @Test
    fun aStrangeStateIsIgnored() =
        runTest {
            val engine = RecordingEngine(answers = listOf(signedIn))
            val redirects = start(engine)
            redirects.expect(SignInProvider.GitHub, "android")

            assertFalse(redirects.deliver("campusmews://auth/github?state=android.someone-else&code=abc"))
            runCurrent()

            assertTrue(engine.requests.isEmpty())
        }

    @Test
    fun aCancelIsTakenOnceAndSignsNobodyIn() =
        runTest {
            val engine = RecordingEngine(answers = listOf(signedIn))
            val redirects = start(engine)
            val state = redirects.expect(SignInProvider.Google, "web")
            val cancel = "http://localhost:8081/?provider=google&state=$state&error=access_denied"

            assertTrue(redirects.deliver(cancel))
            assertFalse(redirects.deliver(cancel))
            runCurrent()

            assertTrue(engine.requests.isEmpty())
        }

    @Test
    fun aRefusedCodeFailsThatProvider() =
        runTest {
            val redirects = start(RecordingEngine(answers = listOf(HttpStatusCode.Unauthorized to "{}")))
            val state = redirects.expect(SignInProvider.GitHub, "android")

            redirects.deliver("campusmews://auth/github?state=$state&code=stale")

            assertEquals(SignInProvider.GitHub, redirects.failed.first())
        }

    @Test
    fun providersGetTheirOwnSignInPages() {
        val github =
            authorizeUrl(ProviderRequest(SignInProvider.GitHub, "gh-id", "http://localhost:8080/auth/github/callback", "android.1"))
        val google = authorizeUrl(ProviderRequest(SignInProvider.Google, "g-id", "http://localhost:8080/auth/google/callback", "web.2"))

        assertEquals(
            "https://github.com/login/oauth/authorize?client_id=gh-id&redirect_uri=http%3A%2F%2Flocalhost%3A8080%2Fauth%2Fgithub%2Fcallback&state=android.1",
            github,
        )
        assertEquals(
            "https://accounts.google.com/o/oauth2/v2/auth?client_id=g-id&redirect_uri=http%3A%2F%2Flocalhost%3A8080%2Fauth%2Fgoogle%2Fcallback&state=web.2&response_type=code&scope=openid",
            google,
        )
    }

    private fun TestScope.start(engine: RecordingEngine): ProviderRedirects {
        val tokens = TokenStore(InMemoryTokenStorage())
        session = Session(AccountApi(createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear)), tokens, { true }, backgroundScope)

        return ProviderRedirects(pending, session, backgroundScope)
    }
}
