package com.staryo.campusmews.common.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineDispatcher

internal class RecordingEngine(
    private val answer: String = "{}",
    private val status: HttpStatusCode = HttpStatusCode.OK,
    private val answers: List<Pair<HttpStatusCode, String>> = emptyList(),
    dispatcher: CoroutineDispatcher? = null,
) {
    val requests = mutableListOf<HttpRequestData>()

    val engine =
        MockEngine(
            MockEngineConfig().apply {
                this.dispatcher = dispatcher
                addHandler { request ->
                    val (answerStatus, answerBody) = answers.getOrElse(requests.size) { status to answer }
                    requests += request
                    respond(answerBody, answerStatus, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))
                }
            },
        )

    val request: HttpRequestData get() = requests.single()

    fun client(token: String? = null): HttpClient = createHttpClient(engine, SERVER_URL, TokenSource { token })

    suspend fun bodyText(): String = request.body.toByteArray().decodeToString()

    companion object {
        const val SERVER_URL = "http://server.test"
    }
}
