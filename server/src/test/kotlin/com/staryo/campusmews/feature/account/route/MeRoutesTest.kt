package com.staryo.campusmews.feature.account.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.feature.common.route.assertError
import com.staryo.campusmews.feature.common.route.photoForm
import com.staryo.campusmews.feature.common.route.signUp
import com.staryo.campusmews.feature.common.rule.TestImages
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.module
import com.staryo.campusmews.plugin.TestServer
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ErrorCode
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.application.Application
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class MeRoutesTest {
    private val photo = TestImages.jpeg(TestImages.redTopLeftQuadrant())

    @Test
    fun meReturnsThePlayerAndItsLogins() =
        testApplication {
            application { accountApp() }
            val signedUp = client.signUp("account-1", "Staryo")

            val response = client.get("/api/me") { bearerAuth(signedUp.accessToken) }

            val me = ApiJson.decodeFromString<Me>(response.bodyAsText())
            assertEquals(signedUp.me, me)
            assertEquals(listOf("google"), me.providers)
        }

    @Test
    fun meNeedsSignIn() =
        testApplication {
            application { accountApp() }

            assertError(HttpStatusCode.Unauthorized, ErrorCode.NOT_SIGNED_IN, client.get("/api/me"))
        }

    @Test
    fun renameChangesTheUsername() =
        testApplication {
            application { accountApp() }
            val token = client.signUp("account-1", "Staryo").accessToken

            val response =
                client.put("/api/me/username") {
                    bearerAuth(token)
                    contentType(ContentType.Application.Json)
                    setBody("""{"username": "Star Yo"}""")
                }

            assertEquals("Star Yo", playerOf(response).username)
        }

    @Test
    fun avatarCanBeSetAndCleared() =
        testApplication {
            application { accountApp() }
            val token = client.signUp("account-1", "Staryo").accessToken

            val set =
                client.put("/api/me/avatar") {
                    bearerAuth(token)
                    setBody(photoForm("photo", photo))
                }
            val cleared = client.delete("/api/me/avatar") { bearerAuth(token) }

            assertNotNull(playerOf(set).avatarUrl)
            assertNull(playerOf(cleared).avatarUrl)
        }

    @Test
    fun avatarWithoutPhotoPartIsAnInvalidRequest() =
        testApplication {
            application { accountApp() }
            val token = client.signUp("account-1", "Staryo").accessToken

            val response =
                client.put("/api/me/avatar") {
                    bearerAuth(token)
                    setBody(photoForm("picture", photo))
                }

            assertError(HttpStatusCode.BadRequest, ErrorCode.INVALID_REQUEST, response)
        }

    @Test
    fun avatarThatIsNotAnImageIsRejected() =
        testApplication {
            application { accountApp() }
            val token = client.signUp("account-1", "Staryo").accessToken

            val response =
                client.put("/api/me/avatar") {
                    bearerAuth(token)
                    setBody(photoForm("photo", "not a photo".toByteArray()))
                }

            assertError(HttpStatusCode.UnprocessableEntity, ErrorCode.IMAGE_INVALID, response)
        }

    @Test
    fun avatarOverTheLimitIsTooLarge() =
        testApplication {
            application { accountApp() }
            val token = client.signUp("account-1", "Staryo").accessToken

            val response =
                client.put("/api/me/avatar") {
                    bearerAuth(token)
                    setBody(photoForm("photo", ByteArray(16 * 1024 * 1024)))
                }

            assertError(HttpStatusCode.PayloadTooLarge, ErrorCode.PHOTO_TOO_LARGE, response)
        }

    @Test
    fun deletedAccountsTokenStopsWorking() =
        testApplication {
            application { accountApp() }
            val token = client.signUp("account-1", "Staryo").accessToken

            val deleted = client.delete("/api/me") { bearerAuth(token) }

            assertEquals(HttpStatusCode.NoContent, deleted.status)
            assertError(HttpStatusCode.Unauthorized, ErrorCode.NOT_SIGNED_IN, client.get("/api/me") { bearerAuth(token) })
        }

    @Test
    fun deleteAccountTakesOnlyTheDeleteFlagForPhotos() =
        testApplication {
            application { accountApp() }
            val token = client.signUp("account-1", "Staryo").accessToken

            assertError(HttpStatusCode.BadRequest, ErrorCode.INVALID_REQUEST, client.delete("/api/me?photos=all") { bearerAuth(token) })
            assertEquals(HttpStatusCode.NoContent, client.delete("/api/me?photos=delete") { bearerAuth(token) }.status)
        }

    private fun Application.accountApp() {
        module(TestServer.modules(TestDatabase.fresh()))
    }

    private suspend fun playerOf(response: HttpResponse): Player = ApiJson.decodeFromString<Player>(response.bodyAsText())
}
