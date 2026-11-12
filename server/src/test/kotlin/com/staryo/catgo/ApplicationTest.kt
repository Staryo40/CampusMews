package com.staryo.catgo

import com.staryo.catgo.config.AdminConfig
import com.staryo.catgo.config.AuthConfig
import com.staryo.catgo.config.ImageStoreKind
import com.staryo.catgo.config.StorageConfig
import com.staryo.catgo.feature.account.service.TokenService
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*
import org.koin.dsl.module
import java.nio.file.Path

private val testModule = module {
    single { TokenService(AuthConfig(jwtSecret = "test-secret", googleClientIds = emptyList(), mockAuth = false)) }
    single { AdminConfig(emptySet()) }
    single { StorageConfig(ImageStoreKind.LOCAL, Path.of("unused"), r2 = null) }
}

class ApplicationTest {

    @Test
    fun healthAnswersOk() = testApplication {
        application {
            module(koinModules = listOf(testModule))
        }
        
        assertEquals(HttpStatusCode.OK, client.get("/health").status)
    }
}