package com.staryo.campusmews.feature.capture.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.service.FakeIdentifier
import com.staryo.campusmews.feature.common.route.assertError
import com.staryo.campusmews.feature.common.route.photoForm
import com.staryo.campusmews.feature.common.rule.TestImages
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.module
import com.staryo.campusmews.plugin.TestServer
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.jetbrains.exposed.v1.jdbc.Database
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

private val ON_CAMPUS = mapOf("lat" to "-6.8908", "lon" to "107.6105")
private val OFF_CAMPUS = mapOf("lat" to "0.0", "lon" to "0.0")

class CaptureRoutesTest {
    private val photo = TestImages.jpeg(TestImages.image(40, 30) { _, _ -> 0x808080 })
    private val cat = IdentifiedCat(Box(5, 5, 30, 25), 15, 0.9f, floatArrayOf(1f, 0f, 0f), "test")

    private lateinit var database: Database
    private lateinit var identifier: FakeIdentifier
    private lateinit var staryo: Uuid
    private lateinit var randy: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        identifier = FakeIdentifier()
        val rows = TestRows(database)
        staryo = rows.user("Staryo")
        randy = rows.user("Randy")
    }

    @Test
    fun uploadAnswersCreatedWithTheReveal() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)

            val response = client.upload(staryo, ON_CAMPUS)

            assertEquals(HttpStatusCode.Created, response.status)
            assertEquals(RevealTier.NEW, ApiJson.decodeFromString<CaptureSummary>(response.bodyAsText()).main.tier)
        }

    @Test
    fun photoWithoutCatsIsNotProcessed() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }

            assertError(HttpStatusCode.UnprocessableEntity, ErrorCode.CAPTURE_NOT_PROCESSED, client.upload(staryo, ON_CAMPUS))
        }

    @Test
    fun uploadOutsideCampusIsRejected() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)

            assertError(HttpStatusCode.Forbidden, ErrorCode.OUTSIDE_CAMPUS, client.upload(staryo, OFF_CAMPUS))
        }

    @Test
    fun uploadWithoutLocationIsInvalid() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)

            assertError(HttpStatusCode.BadRequest, ErrorCode.INVALID_REQUEST, client.upload(staryo, mapOf("lat" to "-6.8908")))
            assertError(
                HttpStatusCode.BadRequest,
                ErrorCode.INVALID_REQUEST,
                client.upload(staryo, mapOf("lat" to "north", "lon" to "107.6105")),
            )
        }

    @Test
    fun malformedUploadIdIsInvalid() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)

            assertError(
                HttpStatusCode.BadRequest,
                ErrorCode.INVALID_REQUEST,
                client.upload(staryo, ON_CAMPUS + ("uploadId" to "not-an-id")),
            )
        }

    @Test
    fun retryWithTheSameUploadIdAnswersTheSameCapture() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)
            val fields = ON_CAMPUS + ("uploadId" to Uuid.random().toString())

            val first = ApiJson.decodeFromString<CaptureSummary>(client.upload(staryo, fields).bodyAsText())
            val retry = client.upload(staryo, fields)

            assertEquals(HttpStatusCode.Created, retry.status)
            assertEquals(first.captureId, ApiJson.decodeFromString<CaptureSummary>(retry.bodyAsText()).captureId)
        }

    @Test
    fun shooterCanDeleteTheirCapture() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)
            val uploaded = ApiJson.decodeFromString<CaptureSummary>(client.upload(staryo, ON_CAMPUS).bodyAsText())

            val response =
                client.delete(
                    "/api/me/captures/${uploaded.captureId}",
                ) { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }
            val reopened = client.get("/api/captures/${uploaded.captureId}") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }

            assertEquals(HttpStatusCode.NoContent, response.status)
            assertEquals(HttpStatusCode.NotFound, reopened.status)
        }

    @Test
    fun othersCannotDeleteACapture() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)
            val uploaded = ApiJson.decodeFromString<CaptureSummary>(client.upload(staryo, ON_CAMPUS).bodyAsText())

            val byRandy = client.delete("/api/me/captures/${uploaded.captureId}") { bearerAuth(TestServer.tokens.issueAccessToken(randy)) }
            val malformed = client.delete("/api/me/captures/not-an-id") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }

            assertEquals(HttpStatusCode.NotFound, byRandy.status)
            assertEquals(HttpStatusCode.NotFound, malformed.status)
        }

    @Test
    fun guestCannotUpload() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }

            val response = client.post("/api/captures") { setBody(photoForm("photo", photo, ON_CAMPUS)) }

            assertError(HttpStatusCode.Unauthorized, ErrorCode.NOT_SIGNED_IN, response)
        }

    @Test
    fun shooterCanReopenTheirCapture() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)
            val uploaded = ApiJson.decodeFromString<CaptureSummary>(client.upload(staryo, ON_CAMPUS).bodyAsText())

            val response = client.get("/api/captures/${uploaded.captureId}") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }

            assertEquals(uploaded, ApiJson.decodeFromString<CaptureSummary>(response.bodyAsText()))
        }

    @Test
    fun othersCannotOpenACapture() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            identifier.cats = listOf(cat)
            val uploaded = ApiJson.decodeFromString<CaptureSummary>(client.upload(staryo, ON_CAMPUS).bodyAsText())

            val response = client.get("/api/captures/${uploaded.captureId}") { bearerAuth(TestServer.tokens.issueAccessToken(randy)) }

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, response)
        }

    @Test
    fun unknownOrMalformedCaptureIsNotFound() =
        testApplication {
            application { module(TestServer.modules(database, identifier = identifier)) }
            val token = TestServer.tokens.issueAccessToken(staryo)

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.get("/api/captures/${Uuid.random()}") { bearerAuth(token) })
            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.get("/api/captures/not-a-uuid") { bearerAuth(token) })
        }

    private suspend fun HttpClient.upload(
        shooter: Uuid,
        fields: Map<String, String>,
    ): HttpResponse =
        post("/api/captures") {
            bearerAuth(TestServer.tokens.issueAccessToken(shooter))
            setBody(photoForm("photo", photo, fields))
        }
}
