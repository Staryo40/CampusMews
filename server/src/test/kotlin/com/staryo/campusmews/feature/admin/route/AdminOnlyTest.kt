package com.staryo.campusmews.feature.admin.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.module
import com.staryo.campusmews.plugin.PLAYER_AUTH
import com.staryo.campusmews.plugin.TestServer
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import org.jetbrains.exposed.v1.jdbc.Database
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.uuid.Uuid

class AdminOnlyTest {
    private lateinit var database: Database
    private lateinit var admin: Uuid
    private lateinit var player: Uuid
    private var routeRan = false

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        val rows = TestRows(database)
        admin = rows.user("Staryo")
        player = rows.user("Randy")
        routeRan = false
    }

    @Test
    fun adminReachesTheRoute() =
        testApplication {
            application { adminApp() }

            val response = client.get("/admin") { bearerAuth(TestServer.tokens.issueAccessToken(admin)) }

            assertEquals(HttpStatusCode.OK, response.status)
        }

    @Test
    fun playerIsRefusedBeforeTheRouteRuns() =
        testApplication {
            application { adminApp() }

            val response = client.get("/admin") { bearerAuth(TestServer.tokens.issueAccessToken(player)) }

            assertEquals(HttpStatusCode.Forbidden, response.status)
            assertEquals(ApiError(ErrorCode.ADMIN_ONLY), ApiJson.decodeFromString<ApiError>(response.bodyAsText()))
            assertFalse(routeRan)
        }

    @Test
    fun guestIsNotSignedIn() =
        testApplication {
            application { adminApp() }

            assertEquals(HttpStatusCode.Unauthorized, client.get("/admin").status)
            assertFalse(routeRan)
        }

    private fun Application.adminApp() {
        module(TestServer.modules(database, admins = setOf(admin)))
        routing {
            authenticate(PLAYER_AUTH) {
                install(AdminOnly)
                get("/admin") {
                    routeRan = true
                    call.respond(HttpStatusCode.OK)
                }
            }
        }
    }
}
