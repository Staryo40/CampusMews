package com.staryo.campusmews.feature.account.data

import com.staryo.campusmews.common.network.RecordingEngine
import com.staryo.campusmews.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.campusmews.common.network.createHttpClient
import com.staryo.campusmews.common.session.InMemoryTokenStorage
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.session.TokenStore
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.sampleStats
import com.staryo.campusmews.feature.collection.api.CollectionApi
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.ApiJson
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class AccountRepositoryTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val meJson = ApiJson.encodeToString(Me(player, listOf("google")))
    private val storage = InMemoryTokenStorage()
    private lateinit var session: Session

    @Test
    fun renameUpdatesTheSessionPlayer() =
        runTest {
            val renamed = player.copy(username = "Kitty")
            val repository = signedInRepository(ApiJson.encodeToString(renamed))

            assertEquals(renamed, repository.rename("Kitty"))
            assertEquals(SessionState.SignedIn(renamed, listOf("google")), session.state.value)
        }

    @Test
    fun setAvatarUpdatesTheSessionPlayer() =
        runTest {
            val withAvatar = player.copy(avatarUrl = "/images/avatar.jpg")
            val repository = signedInRepository(ApiJson.encodeToString(withAvatar))

            assertEquals(withAvatar, repository.setAvatar(byteArrayOf(1, 2, 3)))
            assertEquals(SessionState.SignedIn(withAvatar, listOf("google")), session.state.value)
        }

    @Test
    fun clearAvatarUpdatesTheSessionPlayer() =
        runTest {
            val withoutAvatar = player.copy(username = "Kitty")
            val repository = signedInRepository(ApiJson.encodeToString(withoutAvatar))

            assertEquals(withoutAvatar, repository.clearAvatar())
            assertEquals(SessionState.SignedIn(withoutAvatar, listOf("google")), session.state.value)
        }

    @Test
    fun statsComeFromTheServer() =
        runTest {
            val stats = sampleStats(catsMet = 4, photosThisWeek = 9)
            val repository = signedInRepository(ApiJson.encodeToString(stats))

            assertEquals(stats, repository.stats())
        }

    @Test
    fun deleteAccountSignsOutAndClearsToken() =
        runTest {
            val repository = signedInRepository("{}")

            repository.deleteAccount()

            assertEquals(SessionState.Guest, session.state.value)
            assertNull(storage.read())
        }

    private suspend fun TestScope.signedInRepository(secondAnswer: String): AccountRepository {
        storage.write("access-1")
        val engine = RecordingEngine(answers = listOf(HttpStatusCode.OK to meJson, HttpStatusCode.OK to secondAnswer))
        val tokens = TokenStore(storage)
        val client = createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear)
        val accountApi = AccountApi(client)
        session = Session(accountApi, tokens, { true }, backgroundScope)
        session.restore()

        return AccountRepository(accountApi, CollectionApi(client), session)
    }
}
