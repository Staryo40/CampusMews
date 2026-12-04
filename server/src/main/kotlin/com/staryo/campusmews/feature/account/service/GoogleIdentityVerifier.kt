package com.staryo.campusmews.feature.account.service

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.staryo.campusmews.config.OAuthClient
import com.staryo.campusmews.protocol.request.CredentialKind
import kotlinx.serialization.json.JsonPrimitive
import java.io.IOException
import java.security.GeneralSecurityException

// an ID token from the app, or a code from the web's redirect, exchanged for one with the web client
class GoogleIdentityVerifier(
    clientIds: List<String>,
    private val web: OAuthClient? = null,
    private val redirectUri: String = "",
    private val http: OAuthHttp = OAuthHttp(),
    private val tokenUrl: String = "https://oauth2.googleapis.com/token",
) : IdentityVerifier {
    override val provider: String = "google"

    private val verifier = GoogleIdTokenVerifier.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance())
        .setAudience(clientIds)
        .build()

    override fun accountIdOf(credential: String, kind: CredentialKind): String? = when (kind) {
        CredentialKind.ID_TOKEN -> subjectOf(credential)
        CredentialKind.CODE -> idTokenFor(credential)?.let { subjectOf(it) }
    }

    private fun idTokenFor(code: String): String? {
        val client = web ?: return null
        val answer = http.postForm(
            tokenUrl,
            mapOf(
                "code" to code,
                "client_id" to client.id,
                "client_secret" to client.secret,
                "redirect_uri" to redirectUri,
                "grant_type" to "authorization_code",
            ),
        )

        return (answer?.get("id_token") as? JsonPrimitive)?.content
    }

    private fun subjectOf(idToken: String): String? = try {
        verifier.verify(idToken)?.payload?.subject
    } catch (e: GeneralSecurityException) {
        null
    } catch (e: IOException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }
}
