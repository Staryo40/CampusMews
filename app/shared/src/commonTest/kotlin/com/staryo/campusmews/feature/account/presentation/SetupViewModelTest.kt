package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.network.recordingEngine
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.SignupStore
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.account.data.LocationAskStore
import com.staryo.campusmews.feature.collection.api.CollectionApi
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class SetupViewModelTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val needsUsername =
        HttpStatusCode.OK to ApiJson.encodeToString<SignInResponse>(SignInResponse.NeedsUsername("signup-1", player.id))
    private val signedIn =
        HttpStatusCode.OK to ApiJson.encodeToString<SignInResponse>(SignInResponse.SignedIn("access-1", Me(player, listOf("mock"))))
    private val down = HttpStatusCode.ServiceUnavailable to "{}"
    private val drafts = SignupStore(InMemoryTokenStorage())
    private val locationAsk = LocationAskStore(InMemoryTokenStorage())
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
    fun startsEmptyWithThePromisedIdAndContinueOff() =
        runTest {
            val state = startSetup(recordingEngine(answers = listOf(needsUsername))).state.value

            assertEquals(player.id, state.playerId)
            assertEquals("", state.username)
            assertFalse(state.canContinue)
        }

    @Test
    fun wrongCharacterShowsWhileTypingAndTurnsContinueOff() =
        runTest {
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername)))

            viewModel.change("Raden!")

            assertEquals(UsernameFormatProblem.INVALID_CHARACTER, viewModel.state.value.problem)
            assertFalse(viewModel.state.value.canContinue)
        }

    @Test
    fun shortNameIsOnlyAProblemOnContinueAndNothingIsSent() =
        runTest {
            val engine = recordingEngine(answers = listOf(needsUsername))
            val viewModel = startSetup(engine)

            viewModel.change("ab")
            assertNull(viewModel.state.value.problem)
            viewModel.submit()

            assertEquals(UsernameFormatProblem.TOO_SHORT, viewModel.state.value.problem)
            assertEquals(1, engine.requests.size)
        }

    @Test
    fun theNameStopsAtTwentyCharacters() =
        runTest {
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername)))

            viewModel.change("a".repeat(25))

            assertEquals(20, viewModel.state.value.username.length)
        }

    @Test
    fun validNameIsSentCleanedUpAndSignsIn() =
        runTest {
            val engine = recordingEngine(answers = listOf(needsUsername, signedIn))
            val viewModel = startSetup(engine)

            viewModel.change("  Staryo   Cat ")
            viewModel.submit()
            assertTrue(viewModel.state.value.checking)

            assertEquals(SessionState.SignedIn(player, listOf("mock")), session.state.first { it is SessionState.SignedIn })
            assertNull(viewModel.state.first { it.playerId == null }.signupToken)
            val sent =
                ApiJson.decodeFromString<CompleteSignup>(
                    engine.requests
                        .last()
                        .body
                        .toByteArray()
                        .decodeToString(),
                )
            assertEquals(CompleteSignup("signup-1", "Staryo Cat"), sent)
        }

    @Test
    fun takenNameSaysSoUntilItChanges() =
        runTest {
            val taken = HttpStatusCode.Conflict to ApiJson.encodeToString(ApiError(ErrorCode.USERNAME_TAKEN))
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername, taken)))

            viewModel.change("Gajah Mada")
            viewModel.submit()
            assertEquals("Gajah Mada", viewModel.state.first { it.nameTaken != null }.nameTaken)
            assertFalse(viewModel.state.value.canContinue)
            viewModel.change("Gajah Mad")

            assertNull(viewModel.state.value.nameTaken)
            assertTrue(viewModel.state.value.canContinue)
        }

    @Test
    fun aServerProblemKeepsWhatWasTyped() =
        runTest {
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername, down)))

            viewModel.change("Staryo")
            viewModel.submit()

            assertEquals(SetupNotice.NotSaved, viewModel.notices.first())
            assertEquals("Staryo", viewModel.state.value.username)
            assertFalse(viewModel.state.value.checking)
        }

    @Test
    fun aPictureThatWontUploadIsSaidAfterSigningIn() =
        runTest {
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername, signedIn, down)))

            viewModel.change("Staryo")
            viewModel.setPicture(byteArrayOf(1))
            viewModel.submit()

            assertEquals(SetupNotice.PictureNotKept, viewModel.notices.first())
            assertTrue(session.state.value is SessionState.SignedIn)
        }

    @Test
    fun anUnreadablePictureGoesBackToTheOneMadeForYou() =
        runTest {
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername)))
            viewModel.setPicture(byteArrayOf(1))

            viewModel.setPicture(null)

            assertEquals(SetupNotice.PictureNotKept, viewModel.notices.first())
            assertNull(viewModel.state.value.picture)
        }

    @Test
    fun cancellingGoesBackToGuestAndForgetsTheSignup() =
        runTest {
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername)))
            viewModel.change("Staryo")

            viewModel.cancel()

            assertEquals(SessionState.Guest, session.state.value)
            assertNull(drafts.read())
            assertEquals("", viewModel.state.first { it.playerId == null }.username)
        }

    @Test
    fun locationIsAskedOnceAfterTheJournalStarts() =
        runTest {
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername, signedIn)))

            viewModel.change("Staryo")
            viewModel.submit()
            session.state.first { it is SessionState.SignedIn }

            assertTrue(viewModel.askingLocation.value)
            assertTrue(locationAsk.asked())
            viewModel.leaveLocation()
            assertFalse(viewModel.askingLocation.value)
        }

    @Test
    fun aDeviceThatAskedBeforeSkipsTheLocationPage() =
        runTest {
            locationAsk.markAsked()
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername, signedIn)))

            viewModel.change("Staryo")
            viewModel.submit()
            session.state.first { it is SessionState.SignedIn }

            assertFalse(viewModel.askingLocation.value)
        }

    @Test
    fun aFailedContinueDoesNotAskForLocation() =
        runTest {
            val viewModel = startSetup(recordingEngine(answers = listOf(needsUsername, down)))

            viewModel.change("Staryo")
            viewModel.submit()
            viewModel.state.first { !it.checking }

            assertFalse(viewModel.askingLocation.value)
            assertFalse(locationAsk.asked())
        }

    private suspend fun TestScope.startSetup(engine: RecordingEngine): SetupViewModel {
        val tokens = TokenStore(InMemoryTokenStorage())
        val client = createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear)
        val accountApi = AccountApi(client)
        session = Session(accountApi, tokens, { true }, backgroundScope, drafts)
        session.signIn("google", "mock")

        return SetupViewModel(session, AccountRepository(accountApi, CollectionApi(client), session), locationAsk).also { model ->
            model.state.first {
                it.playerId !=
                    null
            }
        }
    }
}
