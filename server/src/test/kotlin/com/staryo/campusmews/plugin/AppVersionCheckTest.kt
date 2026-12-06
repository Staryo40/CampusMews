package com.staryo.campusmews.plugin

import com.staryo.campusmews.protocol.APP_VERSION_HEADER
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class AppVersionCheckTest {
    @Test
    fun appAtTheMinimumPasses() =
        ping(version = "3") { response ->
            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("pong", response.bodyAsText())
        }

    @Test
    fun appBelowTheMinimumIsRefusedAsTooOld() =
        ping(version = "2") { response ->
            assertEquals(HttpStatusCode.UpgradeRequired, response.status)
            assertEquals(ErrorCode.APP_TOO_OLD, ApiJson.decodeFromString<ApiError>(response.bodyAsText()).code)
        }

    @Test
    fun callWithoutAVersionPasses() =
        ping(version = null) { response ->
            assertEquals(HttpStatusCode.OK, response.status)
        }

    @Test
    fun unreadableVersionPasses() =
        ping(version = "beta") { response ->
            assertEquals(HttpStatusCode.OK, response.status)
        }

    private fun ping(
        version: String?,
        check: suspend (HttpResponse) -> Unit,
    ) = testApplication {
        application {
            configureSerialization()
            configureAppVersionCheck(minimum = 3)
            routing { get("/ping") { call.respondText("pong") } }
        }

        check(client.get("/ping") { version?.let { header(APP_VERSION_HEADER, it) } })
    }
}
