package com.staryo.catgo.feature.collection.route

import com.staryo.catgo.db.TestDatabase
import com.staryo.catgo.db.TestRows
import com.staryo.catgo.enums.DetectionIdentityState.MATCHED
import com.staryo.catgo.feature.common.route.assertError
import com.staryo.catgo.model.capture.CaptureHistoryEntry
import com.staryo.catgo.model.cat.CatSummary
import com.staryo.catgo.model.player.PlayerStats
import com.staryo.catgo.module
import com.staryo.catgo.plugin.TestServer
import com.staryo.catgo.protocol.ApiJson
import com.staryo.catgo.protocol.error.ErrorCode
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.jetbrains.exposed.v1.jdbc.Database
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class CollectionRoutesTest {
    private lateinit var database: Database
    private lateinit var rows: TestRows
    private lateinit var staryo: Uuid
    private lateinit var randy: Uuid
    private lateinit var gary: Uuid
    private lateinit var garyCapture: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        rows = TestRows(database)
        staryo = rows.user("Staryo")
        randy = rows.user("Randy")
        gary = rows.profile("Gary")
        garyCapture = rows.capture(staryo, "gary.jpg")
        rows.detect(garyCapture, gary, MATCHED, revealed = true)
    }

    @Test
    fun collectionHoldsOnlyOwnCatches() = testApplication {
        application { module(TestServer.modules(database)) }
        
        val mine = client.get("/api/me/collection") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }
        val theirs = client.get("/api/me/collection") { bearerAuth(TestServer.tokens.issueAccessToken(randy)) }
        
        assertEquals(listOf(gary), ApiJson.decodeFromString<List<CatSummary>>(mine.bodyAsText()).map { it.id })
        assertEquals(emptyList(), ApiJson.decodeFromString<List<CatSummary>>(theirs.bodyAsText()))
    }

    @Test
    fun statsCountCatsAndCaptures() = testApplication {
        application { module(TestServer.modules(database)) }
        rows.detect(rows.capture(staryo, "gary-again.jpg"), gary, MATCHED, revealed = true)
        
        val response = client.get("/api/me/stats") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }
        
        assertEquals(PlayerStats(catsCaught = 1, captures = 2), ApiJson.decodeFromString<PlayerStats>(response.bodyAsText()))
    }

    @Test
    fun historyListsOwnCaptures() = testApplication {
        application { module(TestServer.modules(database)) }
        
        val response = client.get("/api/me/captures") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }
        val entry = ApiJson.decodeFromString<List<CaptureHistoryEntry>>(response.bodyAsText()).single()
        
        assertEquals(garyCapture, entry.captureId)
        assertEquals("Gary", entry.mainCatName)
    }

    @Test
    fun guestIsNotSignedIn() = testApplication {
        application { module(TestServer.modules(database)) }
        
        for (path in listOf("/api/me/collection", "/api/me/stats", "/api/me/captures")) {
            assertError(HttpStatusCode.Unauthorized, ErrorCode.NOT_SIGNED_IN, client.get(path))
        }
    }
}
