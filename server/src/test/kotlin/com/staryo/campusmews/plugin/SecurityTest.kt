package com.staryo.campusmews.plugin

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.account.route.PlayerPrincipal
import com.staryo.campusmews.module
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class SecurityTest {
    private lateinit var database: Database
    private lateinit var staryo: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        staryo = TestRows(database).user("Staryo")
    }

    @Test
    fun validTokenReachesTheRouteAsItsPlayer() =
        testApplication {
            application { signedInApp() }

            val response = client.get("/me") { bearerAuth(TestServer.tokens.issueAccessToken(staryo)) }

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals(staryo.toString(), response.bodyAsText())
        }

    @Test
    fun missingTokenIsNotSignedIn() =
        testApplication {
            application { signedInApp() }

            assertNotSignedIn(client.get("/me"))
        }

    @Test
    fun badTokenIsNotSignedIn() =
        testApplication {
            application { signedInApp() }

            assertNotSignedIn(client.get("/me") { bearerAuth("not-a-token") })
        }

    @Test
    fun deletedPlayersTokenIsNotSignedIn() =
        testApplication {
            application { signedInApp() }
            val token = TestServer.tokens.issueAccessToken(staryo)
            transaction(database) { AccountRepository().anonymise(staryo) }

            assertNotSignedIn(client.get("/me") { bearerAuth(token) })
        }

    @Test
    fun tokenOfUnknownPlayerIsNotSignedIn() =
        testApplication {
            application { signedInApp() }

            assertNotSignedIn(client.get("/me") { bearerAuth(TestServer.tokens.issueAccessToken(Uuid.random())) })
        }

    private fun io.ktor.server.application.Application.signedInApp() {
        module(TestServer.modules(database))
        routing {
            authenticate(PLAYER_AUTH) {
                get("/me") { call.respondText(call.principal<PlayerPrincipal>()!!.userId.toString()) }
            }
        }
    }

    private suspend fun assertNotSignedIn(response: HttpResponse) {
        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertEquals(ApiError(ErrorCode.NOT_SIGNED_IN), ApiJson.decodeFromString<ApiError>(response.bodyAsText()))
    }
}
