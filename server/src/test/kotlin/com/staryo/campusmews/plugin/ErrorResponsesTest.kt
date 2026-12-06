package com.staryo.campusmews.plugin

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.feature.account.service.AccountRejected
import com.staryo.campusmews.feature.capture.service.CaptureRejected
import com.staryo.campusmews.module
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.request.SetUsername
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.application.Application
import io.ktor.server.plugins.NotFoundException
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class ErrorResponsesTest {
    @Test
    fun accountRejectionKeepsItsCode() =
        testApplication {
            application { failingApp() }

            assertError(HttpStatusCode.Conflict, ErrorCode.USERNAME_TAKEN, client.get("/taken"))
        }

    @Test
    fun captureRejectionKeepsItsCode() =
        testApplication {
            application { failingApp() }

            assertError(HttpStatusCode.Forbidden, ErrorCode.OUTSIDE_CAMPUS, client.get("/outside"))
        }

    @Test
    fun malformedBodyIsAnInvalidRequest() =
        testApplication {
            application { failingApp() }

            val response =
                client.post("/username") {
                    contentType(ContentType.Application.Json)
                    setBody("""{"name": "Staryo"}""")
                }

            assertError(HttpStatusCode.BadRequest, ErrorCode.INVALID_REQUEST, response)
        }

    @Test
    fun wellFormedBodyIsAccepted() =
        testApplication {
            application { failingApp() }

            val response =
                client.post("/username") {
                    contentType(ContentType.Application.Json)
                    setBody("""{"username": "Staryo", "extra": 1}""")
                }

            assertEquals(HttpStatusCode.OK, response.status)
        }

    @Test
    fun missingThingIsNotFound() =
        testApplication {
            application { failingApp() }

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.get("/missing"))
        }

    @Test
    fun unknownUrlIsNotFound() =
        testApplication {
            application { failingApp() }

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, client.get("/no-such-route"))
        }

    @Test
    fun crashIsAServerErrorWithoutDetails() =
        testApplication {
            application { failingApp() }

            assertError(HttpStatusCode.InternalServerError, ErrorCode.SERVER_ERROR, client.get("/crash"))
        }

    private fun Application.failingApp() {
        module(TestServer.modules(TestDatabase.fresh()))
        routing {
            get("/taken") { throw AccountRejected(ErrorCode.USERNAME_TAKEN) }
            get("/outside") { throw CaptureRejected(ErrorCode.OUTSIDE_CAMPUS) }
            get("/missing") { throw NotFoundException() }
            get("/crash") { error("secret detail") }
            post("/username") {
                call.receive<SetUsername>()
                call.respond(HttpStatusCode.OK)
            }
        }
    }

    private suspend fun assertError(
        status: HttpStatusCode,
        code: ErrorCode,
        response: HttpResponse,
    ) {
        assertEquals(status, response.status)
        assertEquals(ApiError(code), ApiJson.decodeFromString<ApiError>(response.bodyAsText()))
    }
}
