package com.staryo.campusmews.feature.account.data

import androidx.compose.runtime.Composable
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.desktop_not_signed_in
import campusmews.app.shared.generated.resources.desktop_signed_in
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.protocol.request.CredentialKind
import com.staryo.campusmews.protocol.response.AuthOptions
import com.sun.net.httpserver.HttpServer
import io.ktor.http.parseQueryString
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.getString
import java.awt.Desktop
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.URI
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import kotlin.time.Duration.Companion.minutes

// how long the browser has to come back before the sign-in is dropped
private val BrowserWait = 3.minutes

@Composable
actual fun rememberProviderLauncher(): ProviderLauncher = DesktopProviderLauncher

// both providers in the browser, coming back to a small server on this computer for that one answer
private object DesktopProviderLauncher : ProviderLauncher {
    override val target: String = "desktop"

    override fun clientIdOf(
        provider: SignInProvider,
        options: AuthOptions,
    ): String? =
        when (provider) {
            SignInProvider.Google -> options.googleDesktopClientId
            SignInProvider.GitHub -> options.githubClientId
        }

    override suspend fun begin(request: ProviderRequest): ProviderResult {
        if (!canOpenBrowser()) return ProviderResult.Failed
        val signedInPage = getString(Res.string.desktop_signed_in)
        val cancelledPage = getString(Res.string.desktop_not_signed_in)
        val answer = CompletableDeferred<Map<String, String>>()
        val server =
            try {
                HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
            } catch (_: IOException) {
                return ProviderResult.Failed
            }
        server.createContext("/") { exchange ->
            val query =
                parseQueryString(exchange.requestURI.rawQuery.orEmpty()).entries().associate { (key, values) ->
                    key to
                        values.first()
                }
            val page = if ("code" in query) signedInPage else cancelledPage
            val body =
                "<!DOCTYPE html><meta charset=\"utf-8\"><title>CampusMews</title><p style=\"font-family:sans-serif\">$page</p>"
                    .encodeToByteArray()
            exchange.responseHeaders.add("Content-Type", "text/html; charset=utf-8")
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
            if ("state" in query) answer.complete(query)
        }
        server.start()
        try {
            val redirectUri = "http://127.0.0.1:${server.address.port}/"
            val verifier = codeVerifier()
            val url = authorizeUrl(request.copy(callbackUrl = redirectUri), codeChallengeOf(verifier))
            withContext(Dispatchers.IO) { openBrowser(url) }
            val query = withTimeoutOrNull(BrowserWait) { answer.await() } ?: return ProviderResult.Cancelled
            if (query["state"] != request.state) return ProviderResult.Failed
            val code = query["code"] ?: return ProviderResult.Cancelled

            return ProviderResult.Credential(code, CredentialKind.CODE, redirectUri, verifier)
        } catch (_: IOException) {
            return ProviderResult.Failed
        } finally {
            server.stop(0)
        }
    }
}

private fun javaCanBrowse(): Boolean = Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)

private fun isLinux(): Boolean = System.getProperty("os.name").orEmpty().startsWith("Linux")

private fun canOpenBrowser(): Boolean = javaCanBrowse() || isLinux()

private fun openBrowser(url: String) {
    if (javaCanBrowse()) {
        Desktop.getDesktop().browse(URI(url))
    } else {
        ProcessBuilder("xdg-open", url).start()
    }
}

// PKCE: 32 random bytes as the verifier, its SHA-256 as the challenge
private fun codeVerifier(): String = ByteArray(32).also { SecureRandom().nextBytes(it) }.let(::base64Url)

private fun codeChallengeOf(verifier: String): String = base64Url(MessageDigest.getInstance("SHA-256").digest(verifier.encodeToByteArray()))

private fun base64Url(bytes: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
