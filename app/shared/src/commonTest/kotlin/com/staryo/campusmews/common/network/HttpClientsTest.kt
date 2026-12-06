package com.staryo.campusmews.common.network

import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.APP_VERSION_HEADER
import io.ktor.client.call.body
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class HttpClientsTest {
    private val playerId = Uuid.parse("0f8fad5b-d9cb-469f-a165-70867728950e")
    private val requests = mutableListOf<HttpRequestData>()
    private val engine =
        MockEngine { request ->
            requests += request
            respond(
                content = """{"id":"$playerId","username":"Staryo","avatarUrl":null,"extra":1}""",
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

    @Test
    fun relativePathsGoToTheServerUrl() =
        runTest {
            createHttpClient(engine, "http://server.test:8080", TokenSource { null }).get("api/me")

            assertEquals("http://server.test:8080/api/me", requests.single().url.toString())
        }

    @Test
    fun everyCallCarriesTheAppVersion() =
        runTest {
            createHttpClient(engine, "http://server.test:8080", TokenSource { null }).get("api/me")

            assertEquals(APP_VERSION.toString(), requests.single().headers[APP_VERSION_HEADER])
        }

    @Test
    fun responsesDecodeIntoCoreModels() =
        runTest {
            val player = createHttpClient(engine, "http://server.test:8080", TokenSource { null }).get("api/me").body<Player>()

            assertEquals(Player(playerId, "Staryo", null), player)
        }
}
