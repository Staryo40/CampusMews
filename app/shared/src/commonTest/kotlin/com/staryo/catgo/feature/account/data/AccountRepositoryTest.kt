package com.staryo.catgo.feature.account.data

import com.staryo.catgo.common.network.RecordingEngine
import com.staryo.catgo.common.network.RecordingEngine.Companion.SERVER_URL
import com.staryo.catgo.common.network.createHttpClient
import com.staryo.catgo.common.session.InMemoryTokenStorage
import com.staryo.catgo.common.session.Session
import com.staryo.catgo.common.session.SessionState
import com.staryo.catgo.common.session.TokenStore
import com.staryo.catgo.feature.account.api.AccountApi
import com.staryo.catgo.feature.collection.api.CollectionApi
import com.staryo.catgo.model.player.Player
import com.staryo.catgo.model.player.PlayerStats
import com.staryo.catgo.protocol.ApiJson
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class AccountRepositoryTest {
    private val player = Player(Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e"), "Staryo", null)
    private val playerJson = ApiJson.encodeToString(player)
    private val storage = InMemoryTokenStorage()
    private lateinit var session: Session

    @Test
    fun renameUpdatesTheSessionPlayer() = runTest {
        val renamed = player.copy(username = "Kitty")
        val repository = signedInRepository(ApiJson.encodeToString(renamed))

        assertEquals(renamed, repository.rename("Kitty"))
        assertEquals(SessionState.SignedIn(renamed), session.state.value)
    }

    @Test
    fun setAvatarUpdatesTheSessionPlayer() = runTest {
        val withAvatar = player.copy(avatarUrl = "/images/avatar.jpg")
        val repository = signedInRepository(ApiJson.encodeToString(withAvatar))

        assertEquals(withAvatar, repository.setAvatar(byteArrayOf(1, 2, 3)))
        assertEquals(SessionState.SignedIn(withAvatar), session.state.value)
    }

    @Test
    fun clearAvatarUpdatesTheSessionPlayer() = runTest {
        val withoutAvatar = player.copy(username = "Kitty")
        val repository = signedInRepository(ApiJson.encodeToString(withoutAvatar))

        assertEquals(withoutAvatar, repository.clearAvatar())
        assertEquals(SessionState.SignedIn(withoutAvatar), session.state.value)
    }

    @Test
    fun statsComeFromTheServer() = runTest {
        val stats = PlayerStats(catsCaught = 4, captures = 9)
        val repository = signedInRepository(ApiJson.encodeToString(stats))

        assertEquals(stats, repository.stats())
    }

    @Test
    fun deleteAccountSignsOutAndClearsToken() = runTest {
        val repository = signedInRepository("{}")

        repository.deleteAccount()

        assertEquals(SessionState.Guest, session.state.value)
        assertNull(storage.read())
    }

    private suspend fun TestScope.signedInRepository(secondAnswer: String): AccountRepository {
        storage.write("access-1")
        val engine = RecordingEngine(answers = listOf(HttpStatusCode.OK to playerJson, HttpStatusCode.OK to secondAnswer))
        val tokens = TokenStore(storage)
        val client = createHttpClient(engine.engine, SERVER_URL, tokens, tokens::clear)
        val accountApi = AccountApi(client)
        session = Session(accountApi, tokens, backgroundScope)
        session.restore()

        return AccountRepository(accountApi, CollectionApi(client), session)
    }
}
