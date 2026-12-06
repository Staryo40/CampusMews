package com.staryo.campusmews.feature.account.service

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

// the few calls a code exchange needs; any failure is null
class OAuthHttp(
    private val client: HttpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
) {
    fun postForm(
        url: String,
        fields: Map<String, String>,
    ): JsonObject? {
        val body = fields.entries.joinToString("&") { (key, value) -> "${encode(key)}=${encode(value)}" }

        return send(
            HttpRequest
                .newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)),
        )
    }

    fun getJson(
        url: String,
        bearer: String,
    ): JsonObject? = send(HttpRequest.newBuilder(URI.create(url)).header("Authorization", "Bearer $bearer").GET())

    private fun send(request: HttpRequest.Builder): JsonObject? =
        try {
            val response =
                client.send(
                    request.header("Accept", "application/json").timeout(Duration.ofSeconds(15)).build(),
                    HttpResponse.BodyHandlers.ofString(),
                )

            if (response.statusCode() in 200..299) Json.parseToJsonElement(response.body()).jsonObject else null
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
            null
        }

    private fun encode(value: String) = URLEncoder.encode(value, Charsets.UTF_8)
}
