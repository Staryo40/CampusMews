package com.staryo.campusmews.feature.account.api

import com.staryo.campusmews.common.network.photoPart
import com.staryo.campusmews.model.player.Me
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.request.CompleteSignup
import com.staryo.campusmews.protocol.request.CredentialKind
import com.staryo.campusmews.protocol.request.SetUsername
import com.staryo.campusmews.protocol.request.SignIn
import com.staryo.campusmews.protocol.response.AuthOptions
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType

class AccountApi(
    private val client: HttpClient,
) {
    suspend fun authOptions(): AuthOptions = client.get("api/auth").body()

    suspend fun signIn(
        provider: String,
        credential: String,
        kind: CredentialKind = CredentialKind.ID_TOKEN,
        redirectUri: String? = null,
        codeVerifier: String? = null,
    ): SignInResponse =
        client
            .post("api/auth/$provider") {
                contentType(ContentType.Application.Json)
                setBody(SignIn(credential, kind, redirectUri, codeVerifier))
            }.body()

    suspend fun completeSignup(
        signupToken: String,
        username: String,
    ): SignInResponse =
        client
            .post("api/account") {
                contentType(ContentType.Application.Json)
                setBody(CompleteSignup(signupToken, username))
            }.body()

    suspend fun me(): Me = client.get("api/me").body()

    suspend fun rename(username: String): Player =
        client
            .put("api/me/username") {
                contentType(ContentType.Application.Json)
                setBody(SetUsername(username))
            }.body()

    suspend fun setAvatar(photo: ByteArray): Player =
        client
            .submitFormWithBinaryData(
                url = "api/me/avatar",
                formData = listOf(photoPart(photo)),
            ) {
                method = HttpMethod.Put
            }.body()

    suspend fun clearAvatar(): Player = client.delete("api/me/avatar").body()

    suspend fun deleteAccount(withPhotos: Boolean) {
        client.delete("api/me") {
            if (withPhotos) parameter("photos", "delete")
        }
    }
}
