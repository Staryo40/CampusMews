package com.staryo.campusmews.plugin

import com.staryo.campusmews.protocol.APP_VERSION_HEADER
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.options
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class CorsTest {
    private val webPage = "http://localhost:8081"

    @Test
    fun anotherSiteMayReadTheResponse() =
        testApplication {
            application {
                configureCors()
                routing { get("/images/a.jpg") { call.respondText("photo") } }
            }

            val response = client.get("/images/a.jpg") { header(HttpHeaders.Origin, webPage) }

            assertEquals("*", response.headers[HttpHeaders.AccessControlAllowOrigin])
        }

    @Test
    fun aSignedInCallFromAnotherSitePassesThePreflight() =
        testApplication {
            application {
                configureCors()
                routing { get("/api/me") { call.respondText("me") } }
            }

            val response =
                client.options("/api/me") {
                    header(HttpHeaders.Origin, webPage)
                    header(HttpHeaders.AccessControlRequestMethod, HttpMethod.Put.value)
                    header(HttpHeaders.AccessControlRequestHeaders, "${HttpHeaders.Authorization}, $APP_VERSION_HEADER")
                }

            assertEquals(HttpStatusCode.OK, response.status)
        }
}
