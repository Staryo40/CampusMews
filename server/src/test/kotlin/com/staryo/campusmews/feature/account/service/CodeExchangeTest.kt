package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.config.OAuthClient
import com.staryo.campusmews.protocol.request.CredentialKind
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// the providers' token and user endpoints, played by a local server
class CodeExchangeTest {
    private val forms = mutableListOf<String>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/token") { exchange ->
            val form = exchange.requestBody.readBytes().decodeToString().also { forms += it }
            val (status, body) = if ("code=good" in form) 200 to """{"access_token":"gh-token","id_token":"not-a-jwt"}""" else 200 to """{"error":"bad_verification_code"}"""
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
        val verifier = GitHubIdentityVerifier(client, "http://localhost:8080/auth/github/callback", tokenUrl = "$base/token", userUrl = "$base/user")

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
        val verifier = GoogleIdentityVerifier(listOf("client-id"), client, "unused", tokenUrl = "$base/token")

        assertNull(verifier.accountIdOf("good", CredentialKind.CODE))
        assertEquals(1, forms.size)
    }

    @Test
    fun googleCodesNeedTheWebClient() {
        val verifier = GoogleIdentityVerifier(listOf("client-id"), web = null, tokenUrl = "$base/token")

        assertNull(verifier.accountIdOf("good", CredentialKind.CODE))
        assertEquals(emptyList(), forms)
    }
}
