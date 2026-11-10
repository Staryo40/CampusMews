package com.staryo.catgo

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {

    @Test
    fun healthAnswersOk() = testApplication {
        application {
            module(koinModules = emptyList())
        }
        
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
    }
}