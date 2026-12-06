package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.config.OAuthClient
import com.staryo.campusmews.protocol.request.CredentialKind
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

// the providers' token and user endpoints, played by a local server
class CodeExchangeTest {
    private val forms = mutableListOf<String>()
    private val server =
        HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            createContext("/token") { exchange ->
                val form =
                    exchange.requestBody
                        .readBytes()
                        .decodeToString()
                        .also { forms += it }
                val (status, body) =
                    if ("code=good" in
                        form
                    ) {
                        200 to """{"access_token":"gh-token","id_token":"not-a-jwt"}"""
                    } else {
                        200 to """{"error":"bad_verification_code"}"""
                    }
                exchange.sendResponseHeaders(status, 0)
                exchange.responseBody.use { it.write(body.encodeToByteArray()) }
            }
            createContext("/user") { exchange ->
                val signedIn = exchange.requestHeaders.getFirst("Authorization") == "Bearer gh-token"
                exchange.sendResponseHeaders(if (signedIn) 200 else 401, 0)
                exchange.responseBody.use { it.write((if (signedIn) """{"id":583231,"login":"octocat"}""" else "{}").encodeToByteArray()) }
            }
            start()
        }
    private val base = "http://127.0.0.1:${server.address.port}"
    private val client = OAuthClient("client-id", "client-secret")

    @AfterTest
    fun stop() {
        server.stop(0)
    }

    @Test
    fun aGitHubCodeBecomesTheAccountId() {
        val verifier =
            GitHubIdentityVerifier(client, "http://localhost:8080/auth/github/callback", tokenUrl = "$base/token", userUrl = "$base/user")

        assertEquals("583231", verifier.accountIdOf("good", CredentialKind.CODE))
        assertEquals(true, forms.single().contains("client_secret=client-secret"))
        assertEquals(true, forms.single().contains("redirect_uri=http%3A%2F%2Flocalhost%3A8080%2Fauth%2Fgithub%2Fcallback"))
    }

    @Test
    fun aRefusedGitHubCodeIsNoAccount() {
        val verifier = GitHubIdentityVerifier(client, "unused", tokenUrl = "$base/token", userUrl = "$base/user")

        assertNull(verifier.accountIdOf("stale", CredentialKind.CODE))
    }

    @Test
    fun gitHubTakesNoIdTokens() {
        val verifier = GitHubIdentityVerifier(client, "unused", tokenUrl = "$base/token", userUrl = "$base/user")

        assertNull(verifier.accountIdOf("good", CredentialKind.ID_TOKEN))
        assertEquals(emptyList(), forms)
    }

    @Test
    fun aGoogleCodeWhoseTokenDoesNotVerifyIsNoAccount() {
        val verifier = GoogleIdentityVerifier(listOf("client-id"), web = client, redirectUri = "unused", tokenUrl = "$base/token")

        assertNull(verifier.accountIdOf("good", CredentialKind.CODE))
        assertEquals(1, forms.size)
    }

    @Test
    fun aDesktopGoogleCodeIsExchangedWithTheDesktopClientAndItsVerifier() {
        val desktop = OAuthClient("desktop-id", "desktop-secret")
        val verifier =
            GoogleIdentityVerifier(listOf("desktop-id"), web = client, desktop = desktop, redirectUri = "unused", tokenUrl = "$base/token")

        verifier.accountIdOf("good", CredentialKind.CODE, Loopback("http://127.0.0.1:5123/", "pkce-verifier"))

        val form = forms.single()
        assertTrue("client_id=desktop-id" in form && "client_secret=desktop-secret" in form)
        assertTrue("code_verifier=pkce-verifier" in form && "redirect_uri=http%3A%2F%2F127.0.0.1%3A5123%2F" in form)
    }

    @Test
    fun aDesktopGitHubCodeGoesBackToItsOwnAddress() {
        val verifier =
            GitHubIdentityVerifier(client, "http://localhost:8080/auth/github/callback", tokenUrl = "$base/token", userUrl = "$base/user")

        assertEquals("583231", verifier.accountIdOf("good", CredentialKind.CODE, Loopback("http://127.0.0.1:5123/", "pkce-verifier")))
        assertTrue("redirect_uri=http%3A%2F%2F127.0.0.1%3A5123%2F" in forms.single())
    }

    @Test
    fun onlyThisComputersAddressIsALoopback() {
        assertEquals(Loopback("http://127.0.0.1:5123/", null), Loopback.of("http://127.0.0.1:5123/", null))
        assertNull(Loopback.of("https://evil.example/", null))
        assertNull(Loopback.of("http://127.0.0.1/", null))
    }

    @Test
    fun googleCodesNeedTheWebClient() {
        val verifier = GoogleIdentityVerifier(listOf("client-id"), web = null, tokenUrl = "$base/token")

        assertNull(verifier.accountIdOf("good", CredentialKind.CODE))
        assertEquals(emptyList(), forms)
    }
}
