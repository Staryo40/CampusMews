package com.staryo.campusmews.feature.cat.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.enums.DetectionIdentityState.MATCHED
import com.staryo.campusmews.enums.DetectionIdentityState.WILD
import com.staryo.campusmews.feature.common.route.assertError
import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.module
import com.staryo.campusmews.plugin.TestServer
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ErrorCode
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

class CatRoutesTest {
    private lateinit var database: Database
    private lateinit var rows: TestRows
    private lateinit var staryo: Uuid
    private lateinit var randy: Uuid
    private lateinit var gary: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        rows = TestRows(database)
        staryo = rows.user("Staryo")
        randy = rows.user("Randy")
        gary = rows.profile("Gary")
        rows.detect(rows.capture(staryo, "gary.jpg"), gary, MATCHED, revealed = true)
    }

    @Test
    fun guestSeesCatsWithoutCaughtFlag() =
        testApplication {
            application { module(TestServer.modules(database)) }

            val cats = ApiJson.decodeFromString<List<CatSummary>>(client.get("/api/cats").bodyAsText())

            assertEquals(listOf(gary), cats.map { it.id })
            assertEquals(null, cats.single().caughtByMe)
        }

    @Test
    fun signedInPlayerSeesWhatTheyCaught() =
        testApplication {
            application { module(TestServer.modules(database)) }

            val mine = client.get("/api/cats") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }
            val theirs = client.get("/api/cats") { bearerAuth(TestServer.tokens.issueAccessToken(randy)) }

            assertEquals(true, ApiJson.decodeFromString<List<CatSummary>>(mine.bodyAsText()).single().caughtByMe)
            assertEquals(false, ApiJson.decodeFromString<List<CatSummary>>(theirs.bodyAsText()).single().caughtByMe)
        }

    @Test
    fun catDetailIsPublic() =
        testApplication {
            application { module(TestServer.modules(database)) }

            val detail = ApiJson.decodeFromString<CatDetail>(client.get("/api/cats/$gary").bodyAsText())

            assertEquals(gary, detail.cat.id)
            assertEquals(1, detail.photos.size)
        }

    @Test
    fun ownNewCatIsHiddenFromOthers() =
        testApplication {
            application { module(TestServer.modules(database)) }
            val newCat = rows.profile()
            rows.detect(rows.capture(staryo, "new.jpg"), newCat, WILD, revealed = true)

            val forShooter = client.get("/api/cats/$newCat") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }

            assertEquals(HttpStatusCode.OK, forShooter.status)
            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.get("/api/cats/$newCat"))
        }

    @Test
    fun unknownCatIsNotFound() =
        testApplication {
            application { module(TestServer.modules(database)) }

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.get("/api/cats/${Uuid.random()}"))
        }

    @Test
    fun malformedIdIsNotFound() =
        testApplication {
            application { module(TestServer.modules(database)) }

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.get("/api/cats/not-a-uuid"))
        }

    @Test
    fun badTokenOnAnOptionalRouteIsNotSignedIn() =
        testApplication {
            application { module(TestServer.modules(database)) }

            assertError(HttpStatusCode.Unauthorized, ErrorCode.NOT_SIGNED_IN, client.get("/api/cats") { bearerAuth("not-a-token") })
        }
}
