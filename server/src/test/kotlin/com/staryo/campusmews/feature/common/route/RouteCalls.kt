package com.staryo.campusmews.feature.common.route

import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlin.test.assertEquals

internal suspend fun HttpClient.postJson(
    path: String,
    json: String,
): HttpResponse =
    post(path) {
        contentType(ContentType.Application.Json)
        setBody(json)
    }

internal suspend fun HttpClient.signIn(credential: String): SignInResponse =
    ApiJson.decodeFromString<SignInResponse>(postJson("/api/auth/google", """{"credential": "$credential"}""").bodyAsText())

internal suspend fun HttpClient.signUp(
    credential: String,
    username: String,
): SignInResponse.SignedIn {
    val signupToken = (signIn(credential) as SignInResponse.NeedsUsername).signupToken
    val response = postJson("/api/account", """{"signupToken": "$signupToken", "username": "$username"}""")

    return ApiJson.decodeFromString<SignInResponse>(response.bodyAsText()) as SignInResponse.SignedIn
}

internal fun photoForm(
    partName: String,
    bytes: ByteArray,
    fields: Map<String, String> = emptyMap(),
) = MultiPartFormDataContent(
    formData {
        for ((name, value) in fields) {
            append(name, value)
        }
        append(
            partName,
            bytes,
            Headers.build {
                append(HttpHeaders.ContentType, "image/jpeg")
                append(HttpHeaders.ContentDisposition, "filename=\"photo.jpg\"")
            },
        )
    },
)

internal suspend fun assertError(
    status: HttpStatusCode,
    code: ErrorCode,
    response: HttpResponse,
) {
    assertEquals(status, response.status)
    assertEquals(ApiError(code), ApiJson.decodeFromString<ApiError>(response.bodyAsText()))
}
