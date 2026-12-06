package com.staryo.campusmews.feature.admin.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.enums.DetectionIdentityState.CONFIRMED
import com.staryo.campusmews.enums.DetectionIdentityState.WILD
import com.staryo.campusmews.feature.admin.AdminRows
import com.staryo.campusmews.feature.admin.service.profile.AdminProfile
import com.staryo.campusmews.feature.admin.service.review.ReviewItem
import com.staryo.campusmews.feature.common.route.assertError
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

class AdminListRoutesTest {
    private lateinit var database: Database
    private lateinit var rows: AdminRows
    private lateinit var staryo: Uuid
    private lateinit var randy: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        rows = AdminRows(database)
        val users = TestRows(database)
        staryo = users.user("Staryo")
        randy = users.user("Randy")
    }

    @Test
    fun reviewQueueHoldsUnconfirmedPhotos() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val gary = rows.profile("Gary")
            rows.photo(gary, CONFIRMED)
            val wild = rows.photo(rows.profile(), WILD, rows.vector(0.95f))

            val response = client.get("/api/admin/review") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }
            val item = ApiJson.decodeFromString<List<ReviewItem>>(response.bodyAsText()).single()

            assertEquals(wild.detectionId, item.detectionId)
            assertEquals(listOf(gary), item.suggestions.map { it.profileId })
        }

    @Test
    fun profilesListEveryCatWithItsPhotos() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val gary = rows.profile("Gary")
            val photo = rows.photo(gary, CONFIRMED)

            val response = client.get("/api/admin/profiles") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }
            val profile = ApiJson.decodeFromString<List<AdminProfile>>(response.bodyAsText()).single()

            assertEquals(gary, profile.id)
            assertEquals("Gary", profile.displayName)
            assertEquals(listOf(photo.detectionId), profile.photos.map { it.detectionId })
        }

    @Test
    fun playerIsAdminOnly() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }

            val response = client.get("/api/admin/profiles") { bearerAuth(TestServer.tokens.issueAccessToken(randy)) }

            assertError(HttpStatusCode.Forbidden, ErrorCode.ADMIN_ONLY, response)
        }

    @Test
    fun guestIsNotSignedIn() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }

            assertError(HttpStatusCode.Unauthorized, ErrorCode.NOT_SIGNED_IN, client.get("/api/admin/review"))
        }
}
