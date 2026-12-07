package com.staryo.campusmews.common.network

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope

internal fun TestScope.mockEngine(handler: MockRequestHandler): MockEngine =
    MockEngine(
        MockEngineConfig().apply {
            dispatcher = StandardTestDispatcher(testScheduler)
            addHandler(handler)
        },
    )

internal fun TestScope.recordingEngine(
    answer: String = "{}",
    status: HttpStatusCode = HttpStatusCode.OK,
    answers: List<Pair<HttpStatusCode, String>> = emptyList(),
): RecordingEngine = RecordingEngine(answer, status, answers, StandardTestDispatcher(testScheduler))
