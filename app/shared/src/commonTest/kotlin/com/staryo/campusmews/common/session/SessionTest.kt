package com.staryo.campusmews.common.session

import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class SessionTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val playerJson = ApiJson.encodeToString(Me(player, listOf("google")))
    private val signedInJson = ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-1", Me(player, listOf("google"))))
    private val needsUsernameJson = ApiJson.encodeToString<SignInResponse>(SignInResponse.NeedsUsername("signup-1", player.id))
    private val storage = InMemoryTokenStorage()
    private val drafts = SignupStore(InMemoryTokenStorage())
    private lateinit var accountApi: AccountApi

    @Test
    fun restoreWithoutTokenIsGuest() =
        runTest {
            val session = startSession(RecordingEngine().engine)

            session.restore()

            assertEquals(SessionState.Guest, session.state.value)
        }

    @Test
    fun restoreWithAcceptedTokenIsSignedIn() =
        runTest {
            val session = startSession(RecordingEngine(playerJson).engine, storedToken = "access-1")

            session.restore()

            assertEquals(SessionState.SignedIn(player, listOf("google")), session.state.value)
        }

    @Test
    fun restoreWithRejectedTokenIsGuestAndClearsToken() =
        runTest {
            val session = startSession(RecordingEngine(status = HttpStatusCode.Unauthorized).engine, storedToken = "access-1")

            session.restore()

            assertEquals(SessionState.Guest, session.state.value)
            assertNull(storage.read())
        }

    @Test
    fun restoreWithoutConnectionWhileOfflineIsOffline() =
        runTest {
            val session =
                startSession(MockEngine { throw IllegalStateException("connection refused") }, storedToken = "access-1", online = false)

            session.restore()

            assertEquals(SessionState.Offline, session.state.value)
            assertEquals("access-1", storage.read())
        }

    @Test
    fun restoreWithoutConnectionWhileOnlineIsUnreachable() =
        runTest {
            val session = startSession(MockEngine { throw IllegalStateException("connection refused") }, storedToken = "access-1")

            session.restore()

            assertEquals(SessionState.Unreachable, session.state.value)
            assertEquals("access-1", storage.read())
        }

    @Test
    fun restoreWithServerErrorIsUnreachableEvenWhenOffline() =
        runTest {
            val session =
                startSession(RecordingEngine(status = HttpStatusCode.ServiceUnavailable).engine, storedToken = "access-1", online = false)

            session.restore()

            assertEquals(SessionState.Unreachable, session.state.value)
        }

    @Test
    fun signInWithKnownAccountIsSignedInAndSavesToken() =
        runTest {
            val session = startSession(RecordingEngine(signedInJson).engine)

            session.signIn("google", "mock")

            assertEquals(SessionState.SignedIn(player, listOf("google")), session.state.value)
            assertEquals("access-1", storage.read())
        }

    @Test
    fun signInWithNewAccountNeedsUsername() =
        runTest {
            val session = startSession(RecordingEngine(needsUsernameJson).engine)

            session.signIn("google", "mock")

            assertEquals(SessionState.NeedsUsername("signup-1", player.id), session.state.value)
            assertNull(storage.read())
        }

    @Test
    fun completeSignupAfterSignInIsSignedIn() =
        runTest {
            val engine = RecordingEngine(answers = listOf(HttpStatusCode.OK to needsUsernameJson, HttpStatusCode.OK to signedInJson))
            val session = startSession(engine.engine)

            session.signIn("google", "mock")
            session.completeSignup("Staryo")

            assertEquals(SessionState.SignedIn(player, listOf("google")), session.state.value)
            assertEquals("access-1", storage.read())
        }

    @Test
    fun anUnfinishedSignupComesBackWithWhatWasTyped() =
        runTest {
            val before = startSession(RecordingEngine(needsUsernameJson).engine)
            before.signIn("google", "mock")
            before.keepSignupName("Sta")
            val after = startSession(RecordingEngine().engine)

            after.restore()

            assertEquals(SessionState.NeedsUsername("signup-1", player.id, "Sta"), after.state.value)
        }

    @Test
    fun aFinishedSignupIsForgotten() =
        runTest {
            val session =
                startSession(
                    RecordingEngine(
                        answers =
                            listOf(
                                HttpStatusCode.OK to needsUsernameJson,
                                HttpStatusCode.OK to signedInJson,
                            ),
                    ).engine,
                )

            session.signIn("google", "mock")
            session.completeSignup("Staryo")

            assertNull(drafts.read())
        }

    @Test
    fun aSignupLeftTooLongEndsAsGuestAndSaysSo() =
        runTest {
            val session =
                startSession(
                    RecordingEngine(
                        answers =
                            listOf(
                                HttpStatusCode.OK to needsUsernameJson,
                                HttpStatusCode.Unauthorized to "{}",
                            ),
                    ).engine,
                )
            val ended = endedEvents(session)
            session.signIn("google", "mock")

            assertFailsWith<ApiException> { session.completeSignup("Staryo") }
            runCurrent()

            assertEquals(SessionState.Guest, session.state.value)
            assertNull(drafts.read())
            assertEquals(1, ended.size)
        }

    @Test
    fun signOutIsGuestAndClearsToken() =
        runTest {
            val session = startSession(RecordingEngine(playerJson).engine, storedToken = "access-1")
            session.restore()

            session.signOut()

            assertEquals(SessionState.Guest, session.state.value)
            assertNull(storage.read())
        }

    @Test
    fun updatePlayerWhileSignedInReplacesThePlayerAndKeepsTheLogins() =
        runTest {
            val session = startSession(RecordingEngine(playerJson).engine, storedToken = "access-1")
            session.restore()
            val renamed = player.copy(username = "Kitty")

            session.updatePlayer(renamed)

            assertEquals(SessionState.SignedIn(renamed, listOf("google")), session.state.value)
        }

    @Test
    fun updatePlayerAsGuestChangesNothing() =
        runTest {
            val session = startSession(RecordingEngine().engine)
            session.restore()

            session.updatePlayer(player)

            assertEquals(SessionState.Guest, session.state.value)
        }

    @Test
    fun rejectedLaterRequestDropsToGuest() =
        runTest {
            val engine = RecordingEngine(answers = listOf(HttpStatusCode.OK to playerJson, HttpStatusCode.Unauthorized to "{}"))
            val session = startSession(engine.engine, storedToken = "access-1")
            session.restore()
            runCurrent()

            assertFailsWith<ApiException> { accountApi.rename("Kitty") }
            runCurrent()

            assertEquals(SessionState.Guest, session.state.value)
            assertNull(storage.read())
        }

    @Test
    fun rejectedLaterRequestSaysTheSessionEnded() =
        runTest {
            val engine = RecordingEngine(answers = listOf(HttpStatusCode.OK to playerJson, HttpStatusCode.Unauthorized to "{}"))
            val session = startSession(engine.engine, storedToken = "access-1")
            val ended = endedEvents(session)
            session.restore()
            runCurrent()

            assertFailsWith<ApiException> { accountApi.rename("Kitty") }
            runCurrent()

            assertEquals(1, ended.size)
        }

    @Test
    fun signOutDoesNotSayTheSessionEnded() =
        runTest {
            val session = startSession(RecordingEngine(playerJson).engine, storedToken = "access-1")
            val ended = endedEvents(session)
            session.restore()

            session.signOut()
            runCurrent()

            assertEquals(0, ended.size)
        }

    @Test
    fun restoreRefusedAsTooOldIsTooOld() =
        runTest {
            val tooOld = ApiJson.encodeToString(ApiError(ErrorCode.APP_TOO_OLD))
            val session = startSession(RecordingEngine(tooOld, HttpStatusCode.UpgradeRequired).engine, storedToken = "access-1")

            session.restore()

            assertEquals(SessionState.TooOld, session.state.value)
            assertEquals("access-1", storage.read())
        }

    @Test
    fun retryAfterUnreachableIsSignedIn() =
        runTest {
            val engine = RecordingEngine(answers = listOf(HttpStatusCode.ServiceUnavailable to "{}", HttpStatusCode.OK to playerJson))
            val session = startSession(engine.engine, storedToken = "access-1")
            session.restore()
            assertEquals(SessionState.Unreachable, session.state.value)

            session.retry()

            assertEquals(SessionState.SignedIn(player, listOf("google")), session.state.value)
        }

    private fun TestScope.endedEvents(session: Session): List<Unit> {
        val events = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { session.ended.toList(events) }

        return events
    }

    private fun TestScope.startSession(
        engine: HttpClientEngine,
        storedToken: String? = null,
        online: Boolean = true,
    ): Session {
        storedToken?.let(storage::write)
        val tokens = TokenStore(storage)
        accountApi = AccountApi(createHttpClient(engine, SERVER_URL, tokens, tokens::clear))

        return Session(accountApi, tokens, { online }, backgroundScope, drafts)
    }
}
