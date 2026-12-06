package com.staryo.campusmews.common.network

import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ApiErrorsTest {
    @Test
    fun errorAnswerCarriesTheServerCode() =
        runTest {
            val client = clientAnswering(HttpStatusCode.NotFound, """{"code":"NOT_FOUND"}""")

            val error = assertFailsWith<ApiException> { client.get("api/cats/x") }

            assertEquals(404, error.status)
            assertEquals(ErrorCode.NOT_FOUND, error.code)
        }

    @Test
    fun errorAnswerWithoutACodeKeepsTheStatus() =
        runTest {
            val client = clientAnswering(HttpStatusCode.BadGateway, "<html>bad gateway</html>")

            val error = assertFailsWith<ApiException> { client.get("api/me") }

            assertEquals(502, error.status)
            assertNull(error.code)
        }

    @Test
    fun unreachableServerHasNoStatusOrCode() =
        runTest {
            val client =
                createHttpClient(
                    MockEngine { throw IllegalStateException("connection refused") },
                    "http://server.test",
                    TokenSource { null },
                )

            val error = assertFailsWith<ApiException> { client.get("api/me") }

            assertNull(error.status)
            assertNull(error.code)
        }

    @Test
    fun successfulAnswerPassesThrough() =
        runTest {
            val client = clientAnswering(HttpStatusCode.OK, "{}")

            assertEquals(200, client.get("api/me").status.value)
        }

    private fun clientAnswering(
        status: HttpStatusCode,
        body: String,
    ) = createHttpClient(
        MockEngine {
            respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
        },
        "http://server.test",
        TokenSource { null },
    )
}
