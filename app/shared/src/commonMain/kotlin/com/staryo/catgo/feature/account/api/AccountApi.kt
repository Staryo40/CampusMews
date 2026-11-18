package com.staryo.catgo.feature.account.api

import com.staryo.catgo.common.network.photoPart
import com.staryo.catgo.model.player.Player
import com.staryo.catgo.protocol.request.CompleteSignup
import com.staryo.catgo.protocol.request.SetUsername
import com.staryo.catgo.protocol.request.SignIn
import com.staryo.catgo.protocol.response.SignInResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType

class AccountApi(private val client: HttpClient) {
    suspend fun signIn(provider: String, credential: String): SignInResponse = client.post("api/auth/$provider") {
        contentType(ContentType.Application.Json)
        setBody(SignIn(credential))
    }.body()

    suspend fun completeSignup(signupToken: String, username: String): SignInResponse = client.post("api/account") {
        contentType(ContentType.Application.Json)
        setBody(CompleteSignup(signupToken, username))
    }.body()

    suspend fun me(): Player = client.get("api/me").body()

    suspend fun rename(username: String): Player = client.put("api/me/username") {
        contentType(ContentType.Application.Json)
        setBody(SetUsername(username))
    }.body()

    suspend fun setAvatar(photo: ByteArray): Player = client.submitFormWithBinaryData(
        url = "api/me/avatar",
        formData = listOf(photoPart(photo)),
    ) {
        method = HttpMethod.Put
    }.body()

    suspend fun clearAvatar(): Player = client.delete("api/me/avatar").body()

    suspend fun deleteAccount() {
        client.delete("api/me")
    }
}
