package com.staryo.campusmews.feature.account.service

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import java.io.IOException
import java.security.GeneralSecurityException

class GoogleIdentityVerifier(clientIds: List<String>) : IdentityVerifier {
    override val provider: String = "google"

    private val verifier = GoogleIdTokenVerifier.Builder(NetHttpTransport(), GsonFactory.getDefaultInstance())
        .setAudience(clientIds)
        .build()

    override fun accountIdOf(credential: String): String? = try {
        verifier.verify(credential)?.payload?.subject
    } catch (e: GeneralSecurityException) {
        null
    } catch (e: IOException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }
}
