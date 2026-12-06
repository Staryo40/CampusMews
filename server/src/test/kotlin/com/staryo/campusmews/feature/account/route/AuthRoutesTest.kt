package com.staryo.campusmews.feature.account.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.feature.account.service.FakeIdentityVerifier
import com.staryo.campusmews.feature.account.service.IdentityVerifier
import com.staryo.campusmews.feature.account.service.MockIdentityVerifier
import com.staryo.campusmews.feature.account.service.SAMPLE_ACCOUNT
import com.staryo.campusmews.feature.common.route.assertError
import com.staryo.campusmews.feature.common.route.postJson
import com.staryo.campusmews.feature.common.route.signIn
import com.staryo.campusmews.feature.common.route.signUp
import com.staryo.campusmews.module
import com.staryo.campusmews.plugin.TestServer
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.response.AuthOptions
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.application.Application
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AuthRoutesTest {
    @Test
    fun newPlayerNeedsUsername() =
        testApplication {
            application { accountApp() }

            assertIs<SignInResponse.NeedsUsername>(client.signIn("account-1"))
        }

    @Test
    fun signupAnswersCreatedAndSignsIn() =
        testApplication {
            application { accountApp() }
            val signupToken = (client.signIn("account-1") as SignInResponse.NeedsUsername).signupToken

            val response = client.postJson("/api/account", """{"signupToken": "$signupToken", "username": "Staryo"}""")

            assertEquals(HttpStatusCode.Created, response.status)
            assertIs<SignInResponse.SignedIn>(ApiJson.decodeFromString<SignInResponse>(response.bodyAsText()))
        }

    @Test
    fun signedUpPlayerSignsInDirectly() =
        testApplication {
            application { accountApp() }
            val signedUp = client.signUp("account-1", "Staryo")

            val signedIn = assertIs<SignInResponse.SignedIn>(client.signIn("account-1"))

            assertEquals(signedUp.me, signedIn.me)
        }

    @Test
    fun realSignInOffersNoSamplePlayer() =
        testApplication {
            application { accountApp() }

            assertEquals(
                AuthOptions(mock = false, samplePlayer = null, googleClientId = "web-id", publicUrl = "http://localhost:8080"),
                client.authOptions(),
            )
        }

    @Test
    fun localModeOffersTheSamplePlayer() =
        testApplication {
            application { accountApp(MockIdentityVerifier()) }
            val sample = client.signUp(SAMPLE_ACCOUNT, "Raden Wijaya").me.player

            assertEquals(AuthOptions(mock = true, samplePlayer = sample), client.authOptions())
        }

    @Test
    fun unknownProviderIsNotFound() =
        testApplication {
            application { accountApp() }

            assertError(
                HttpStatusCode.NotFound,
                ErrorCode.NOT_FOUND,
                client.postJson("/api/auth/banana", """{"credential": "account-1"}"""),
            )
        }

    @Test
    fun rejectedCredentialIsNotSignedIn() =
        testApplication {
            application { accountApp() }

            assertError(
                HttpStatusCode.Unauthorized,
                ErrorCode.NOT_SIGNED_IN,
                client.postJson("/api/auth/google", """{"credential": "forged"}"""),
            )
        }

    @Test
    fun takenUsernameIsAConflict() =
        testApplication {
            application { accountApp() }
            client.signUp("account-1", "Staryo")
            val signupToken = (client.signIn("account-2") as SignInResponse.NeedsUsername).signupToken

            val response = client.postJson("/api/account", """{"signupToken": "$signupToken", "username": "staryo"}""")

            assertError(HttpStatusCode.Conflict, ErrorCode.USERNAME_TAKEN, response)
        }

    @Test
    fun invalidUsernameIsUnprocessable() =
        testApplication {
            application { accountApp() }
            val signupToken = (client.signIn("account-1") as SignInResponse.NeedsUsername).signupToken

            val response = client.postJson("/api/account", """{"signupToken": "$signupToken", "username": "no!"}""")

            assertError(HttpStatusCode.UnprocessableEntity, ErrorCode.USERNAME_INVALID, response)
        }

    @Test
    fun missingFieldIsAnInvalidRequest() =
        testApplication {
            application { accountApp() }

            assertError(HttpStatusCode.BadRequest, ErrorCode.INVALID_REQUEST, client.postJson("/api/auth/google", """{}"""))
        }

    @Test
    fun wrongContentTypeIsAnInvalidRequest() =
        testApplication {
            application { accountApp() }

            val response =
                client.post("/api/auth/google") {
                    contentType(ContentType.Text.Plain)
                    setBody("""{"credential": "account-1"}""")
                }

            assertError(HttpStatusCode.BadRequest, ErrorCode.INVALID_REQUEST, response)
        }

    @Test
    fun aCodeSignsInLikeAnIdToken() =
        testApplication {
            application { accountApp() }
            client.signUp("account-1", "Staryo")

            val response = client.postJson("/api/auth/google", """{"credential": "code-1", "kind": "CODE"}""")

            assertIs<SignInResponse.SignedIn>(ApiJson.decodeFromString<SignInResponse>(response.bodyAsText()))
        }

    @Test
    fun aRedirectAddressThatIsNotThisComputerIsRefused() =
        testApplication {
            application { accountApp() }

            val response =
                client.postJson(
                    "/api/auth/google",
                    """{"credential": "code-1", "kind": "CODE", "redirectUri": "https://evil.example/"}""",
                )

            assertError(HttpStatusCode.BadRequest, ErrorCode.INVALID_REQUEST, response)
        }

    @Test
    fun theCallbackForwardsTheCodeToTheAndroidApp() =
        testApplication {
            application { accountApp() }

            val response = noRedirects().get("/auth/google/callback?code=abc&state=android.xyz")

            assertEquals(HttpStatusCode.Found, response.status)
            assertEquals("campusmews://auth/google?provider=google&state=android.xyz&code=abc", response.headers[HttpHeaders.Location])
        }

    @Test
    fun theCallbackForwardsACancelToTheWebApp() =
        testApplication {
            application { accountApp() }

            val response = noRedirects().get("/auth/google/callback?error=access_denied&state=web.xyz")

            assertEquals("http://localhost:8081/?provider=google&state=web.xyz&error=access_denied", response.headers[HttpHeaders.Location])
        }

    @Test
    fun theCallbackRefusesAnUnknownTarget() =
        testApplication {
            application { accountApp() }

            assertError(
                HttpStatusCode.BadRequest,
                ErrorCode.INVALID_REQUEST,
                noRedirects().get("/auth/google/callback?code=abc&state=evil.xyz"),
            )
        }

    @Test
    fun theCallbackOfAnUnknownProviderIsNotFound() =
        testApplication {
            application { accountApp() }

            assertError(HttpStatusCode.NotFound, ErrorCode.NOT_FOUND, noRedirects().get("/auth/banana/callback?code=abc&state=web.xyz"))
        }

    private fun ApplicationTestBuilder.noRedirects(): HttpClient = createClient { followRedirects = false }

    private suspend fun HttpClient.authOptions(): AuthOptions = ApiJson.decodeFromString(get("/api/auth").bodyAsText())

    private fun Application.accountApp(verifier: IdentityVerifier = FakeIdentityVerifier()) {
        module(TestServer.modules(TestDatabase.fresh(), verifier = verifier))
    }
}
