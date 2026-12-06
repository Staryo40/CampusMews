package com.staryo.campusmews.feature.account.service

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.staryo.campusmews.config.OAuthClient
import com.staryo.campusmews.protocol.request.CredentialKind
import kotlinx.serialization.json.JsonPrimitive
import java.io.IOException
import java.security.GeneralSecurityException

// an ID token from the app, or a code exchanged for one: the web's with the web client, the desktop's with the desktop client
class GoogleIdentityVerifier(
    clientIds: List<String>,
    private val web: OAuthClient? = null,
    private val desktop: OAuthClient? = null,
    private val redirectUri: String = "",
    private val http: OAuthHttp = OAuthHttp(),
    private val tokenUrl: String = "https://oauth2.googleapis.com/token",
) : IdentityVerifier {
    override val provider: String = "google"

    private val verifier =
        GoogleIdTokenVerifier
            .Builder(NetHttpTransport(), GsonFactory.getDefaultInstance())
            .setAudience(clientIds)
            .build()

    override fun accountIdOf(
        credential: String,
        kind: CredentialKind,
        loopback: Loopback?,
    ): String? =
        when (kind) {
            CredentialKind.ID_TOKEN -> subjectOf(credential)
            CredentialKind.CODE -> idTokenFor(credential, loopback)?.let { subjectOf(it) }
        }

    private fun idTokenFor(
        code: String,
        loopback: Loopback?,
    ): String? {
        val client = (if (loopback == null) web else desktop) ?: return null
        val fields =
            mapOf(
                "code" to code,
                "client_id" to client.id,
                "client_secret" to client.secret,
                "redirect_uri" to (loopback?.redirectUri ?: redirectUri),
                "grant_type" to "authorization_code",
            ) + listOfNotNull(loopback?.codeVerifier?.let { "code_verifier" to it })
        val answer = http.postForm(tokenUrl, fields)

        return (answer?.get("id_token") as? JsonPrimitive)?.content
    }

    private fun subjectOf(idToken: String): String? =
        try {
            verifier.verify(idToken)?.payload?.subject
        } catch (e: GeneralSecurityException) {
            null
        } catch (e: IOException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
}
