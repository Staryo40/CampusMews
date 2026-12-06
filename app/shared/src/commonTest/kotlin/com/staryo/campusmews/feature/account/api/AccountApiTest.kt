package com.staryo.campusmews.feature.account.api

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class AccountApiTest {
    private val playerId = Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e")
    private val playerJson = """{"id":"$playerId","username":"Staryo","avatarUrl":null}"""
    private val player = Player(playerId, "Staryo", null)

    @Test
    fun signInPostsTheCredentialAndReadsSignedIn() =
        runTest {
            val recording =
                RecordingEngine("""{"type":"signedIn","accessToken":"tok","me":{"player":$playerJson,"providers":["google"]}}""")

            val response = AccountApi(recording.client()).signIn("google", "cred-1")

            assertCall(recording, HttpMethod.Post, "/api/auth/google")
            assertEquals("""{"credential":"cred-1"}""", recording.bodyText())
            assertEquals(SignInResponse.SignedIn("tok", Me(player, listOf("google"))), response)
        }

    @Test
    fun signInReadsNeedsUsername() =
        runTest {
            val recording = RecordingEngine("""{"type":"needsUsername","signupToken":"sign-1","playerId":"$playerId"}""")

            val response = AccountApi(recording.client()).signIn("google", "cred-1")

            assertEquals(SignInResponse.NeedsUsername("sign-1", player.id), response)
        }

    @Test
    fun completeSignupPostsTokenAndUsername() =
        runTest {
            val recording =
                RecordingEngine("""{"type":"signedIn","accessToken":"tok","me":{"player":$playerJson,"providers":["google"]}}""")

            AccountApi(recording.client()).completeSignup("sign-1", "Staryo")

            assertCall(recording, HttpMethod.Post, "/api/account")
            assertEquals("""{"signupToken":"sign-1","username":"Staryo"}""", recording.bodyText())
        }

    @Test
    fun meReadsThePlayerAndItsLogins() =
        runTest {
            val recording = RecordingEngine("""{"player":$playerJson,"providers":["google"]}""")

            val result = AccountApi(recording.client()).me()

            assertCall(recording, HttpMethod.Get, "/api/me")
            assertEquals(Me(player, listOf("google")), result)
        }

    @Test
    fun renamePutsTheUsername() =
        runTest {
            val recording = RecordingEngine(playerJson)

            AccountApi(recording.client()).rename("STARYO")

            assertCall(recording, HttpMethod.Put, "/api/me/username")
            assertEquals("""{"username":"STARYO"}""", recording.bodyText())
        }

    @Test
    fun setAvatarPutsAJpegPhotoPart() =
        runTest {
            val recording = RecordingEngine(playerJson)

            AccountApi(recording.client()).setAvatar(byteArrayOf(1, 2, 3))
            val body = recording.bodyText()

            assertCall(recording, HttpMethod.Put, "/api/me/avatar")
            assertTrue("Content-Disposition: form-data; name=\"photo\"; filename=\"photo.jpg\"" in body, body)
            assertTrue("Content-Type: image/jpeg" in body, body)
        }

    @Test
    fun clearAvatarDeletesIt() =
        runTest {
            val recording = RecordingEngine(playerJson)

            AccountApi(recording.client()).clearAvatar()

            assertCall(recording, HttpMethod.Delete, "/api/me/avatar")
        }

    @Test
    fun deleteAccountDeletesMe() =
        runTest {
            val recording = RecordingEngine()

            AccountApi(recording.client()).deleteAccount(withPhotos = false)

            assertCall(recording, HttpMethod.Delete, "/api/me")
            assertNull(recording.request.url.parameters["photos"])
        }

    @Test
    fun deleteAccountWithPhotosAsksForIt() =
        runTest {
            val recording = RecordingEngine()

            AccountApi(recording.client()).deleteAccount(withPhotos = true)

            assertCall(recording, HttpMethod.Delete, "/api/me")
            assertEquals("delete", recording.request.url.parameters["photos"])
        }

    private fun assertCall(
        recording: RecordingEngine,
        method: HttpMethod,
        path: String,
    ) {
        assertEquals(method, recording.request.method)
        assertEquals(path, recording.request.url.encodedPath)
    }
}
