package com.staryo.campusmews.feature.admin.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.enums.DetectionIdentityState.CONFIRMED
import com.staryo.campusmews.enums.DetectionIdentityState.WILD
import com.staryo.campusmews.feature.admin.AdminRows
import com.staryo.campusmews.feature.admin.protocol.response.NewCat
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.common.route.assertError
import com.staryo.campusmews.module
import com.staryo.campusmews.plugin.TestServer
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class CurationRoutesTest {
    private val captures = CaptureRepository()
    private val cats = CatRepository()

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
    fun confirmMarksThePhotoConfirmed() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val photo = rows.photo(rows.profile(), WILD)

            val response = client.adminPost("/api/admin/detections/${photo.detectionId}/confirm")

            assertEquals(HttpStatusCode.NoContent, response.status)
            assertEquals(CONFIRMED, stateOf(photo.detectionId))
        }

    @Test
    fun moveSendsThePhotoToAnotherCat() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val gary = rows.profile("Gary")
            val photo = rows.photo(rows.profile(), WILD)

            val response = client.adminPost("/api/admin/detections/${photo.detectionId}/move", """{"profileId": "$gary"}""")

            assertEquals(HttpStatusCode.NoContent, response.status)
            assertEquals(gary, profileOf(photo.detectionId))
        }

    @Test
    fun newCatAnswersCreatedWithTheNewProfile() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val gary = rows.profile("Gary")
            rows.photo(gary)
            val photo = rows.photo(gary, WILD)

            val response = client.adminPost("/api/admin/detections/${photo.detectionId}/new-cat")

            assertEquals(HttpStatusCode.Created, response.status)
            assertEquals(profileOf(photo.detectionId), ApiJson.decodeFromString<NewCat>(response.bodyAsText()).profileId)
        }

    @Test
    fun mergeMovesEveryPhotoAndRemovesTheOldCat() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val gary = rows.profile("Gary")
            val duplicate = rows.profile()
            val photo = rows.photo(duplicate, WILD)

            val response = client.adminPost("/api/admin/profiles/$duplicate/merge", """{"intoProfileId": "$gary"}""")

            assertEquals(HttpStatusCode.NoContent, response.status)
            assertEquals(gary, profileOf(photo.detectionId))
            assertNull(transaction(database) { cats.profile(duplicate) })
        }

    @Test
    fun mergeIntoItselfIsInvalid() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val gary = rows.profile("Gary")

            val response = client.adminPost("/api/admin/profiles/$gary/merge", """{"intoProfileId": "$gary"}""")

            assertError(HttpStatusCode.BadRequest, ErrorCode.INVALID_REQUEST, response)
        }

    @Test
    fun renameSetsAndClearsTheName() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val cat = rows.profile()

            assertEquals(HttpStatusCode.NoContent, client.adminPut("/api/admin/profiles/$cat/name", """{"name": "Gary"}""").status)
            assertEquals("Gary", nameOf(cat))

            assertEquals(HttpStatusCode.NoContent, client.adminPut("/api/admin/profiles/$cat/name", """{"name": null}""").status)
            assertNull(nameOf(cat))
        }

    @Test
    fun coverMustBeAPhotoOfThatCat() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val gary = rows.profile("Gary")
            val own = rows.photo(gary)
            val other = rows.photo(rows.profile("Mochi"))

            assertEquals(
                HttpStatusCode.NoContent,
                client.adminPut("/api/admin/profiles/$gary/cover", """{"captureId": "${own.captureId}"}""").status,
            )
            assertEquals(own.captureId, transaction(database) { cats.profile(gary)!!.coverCaptureId })

            val response = client.adminPut("/api/admin/profiles/$gary/cover", """{"captureId": "${other.captureId}"}""")
            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, response)
        }

    @Test
    fun unknownTargetsAreNotFound() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val photo = rows.photo(rows.profile(), WILD)

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.adminPost("/api/admin/detections/${Uuid.random()}/confirm"))
            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.adminPost("/api/admin/detections/${Uuid.random()}/new-cat"))
            assertError(
                HttpStatusCode.NotFound,
                ErrorCode.NOT_FOUND,
                client.adminPost("/api/admin/detections/${photo.detectionId}/move", """{"profileId": "${Uuid.random()}"}"""),
            )
            assertError(
                HttpStatusCode.NotFound,
                ErrorCode.NOT_FOUND,
                client.adminPut("/api/admin/profiles/${Uuid.random()}/name", """{"name": "Gary"}"""),
            )
        }

    @Test
    fun playerIsAdminOnly() =
        testApplication {
            application { module(TestServer.modules(database, admins = setOf(staryo))) }
            val photo = rows.photo(rows.profile(), WILD)

            val response =
                client.post(
                    "/api/admin/detections/${photo.detectionId}/confirm",
                ) { bearerAuth(TestServer.tokens.issueAccessToken(randy)) }

            assertError(HttpStatusCode.Forbidden, ErrorCode.ADMIN_ONLY, response)
            assertEquals(WILD, stateOf(photo.detectionId))
        }

    private suspend fun HttpClient.adminPost(
        path: String,
        json: String? = null,
    ): HttpResponse =
        post(path) {
            bearerAuth(TestServer.tokens.issueAccessToken(staryo))
            if (json != null) {
                contentType(ContentType.Application.Json)
                setBody(json)
            }
        }

    private suspend fun HttpClient.adminPut(
        path: String,
        json: String,
    ): HttpResponse =
        put(path) {
            bearerAuth(TestServer.tokens.issueAccessToken(staryo))
            contentType(ContentType.Application.Json)
            setBody(json)
        }

    private fun stateOf(detection: Uuid) =
        transaction(database) {
            captures.detectionsOf(captures.detectionOwner(detection)!!.captureId).single { it.id == detection }.state
        }

    private fun profileOf(detection: Uuid) = transaction(database) { captures.detectionOwner(detection)!!.profileId }

    private fun nameOf(profile: Uuid) = transaction(database) { cats.profile(profile)!!.name }
}
