package com.staryo.catgo.common.network

import com.staryo.catgo.protocol.ApiJson
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json

fun createHttpClient(engine: HttpClientEngine, serverUrl: String): HttpClient = HttpClient(engine) {
    install(ContentNegotiation) {
        json(ApiJson)
    }
    defaultRequest {
        url(serverUrl)
    }
}
