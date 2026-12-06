package com.staryo.campusmews.common.network

import com.staryo.campusmews.protocol.APP_VERSION_HEADER
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.error.ApiError
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlin.coroutines.cancellation.CancellationException

fun createHttpClient(
    engine: HttpClientEngine,
    serverUrl: String,
    tokens: TokenSource,
    onUnauthorized: () -> Unit = {},
): HttpClient =
    HttpClient(engine) {
        install(ContentNegotiation) {
            json(ApiJson)
        }
        HttpResponseValidator {
            validateResponse { response ->
                if (response.status == HttpStatusCode.Unauthorized &&
                    HttpHeaders.Authorization in response.call.request.headers
                ) {
                    onUnauthorized()
                }
                if (!response.status.isSuccess()) throw ApiException(response.status.value, errorCodeOf(response))
            }
            handleResponseExceptionWithRequest { cause, _ ->
                if (cause !is ApiException && cause !is CancellationException) throw ApiException(null, null, cause)
            }
        }
        defaultRequest {
            url(serverUrl)
            header(APP_VERSION_HEADER, APP_VERSION.toString())
            tokens.current()?.let { header(HttpHeaders.Authorization, "Bearer $it") }
        }
    }

private suspend fun errorCodeOf(response: HttpResponse) =
    try {
        ApiJson.decodeFromString<ApiError>(response.bodyAsText()).code
    } catch (e: IllegalArgumentException) {
        null
    }
