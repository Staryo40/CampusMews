package com.staryo.campusmews

import com.staryo.campusmews.config.AdminConfig
import com.staryo.campusmews.config.AuthConfig
import com.staryo.campusmews.config.ImageStoreKind
import com.staryo.campusmews.config.StorageConfig
import com.staryo.campusmews.feature.account.service.TokenService
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import org.koin.dsl.module
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

private val testModule =
    module {
        single { TokenService(AuthConfig(jwtSecret = "test-secret", googleClientIds = emptyList(), mockAuth = false)) }
        single { AdminConfig(emptySet()) }
        single { StorageConfig(ImageStoreKind.LOCAL, Path.of("unused"), r2 = null) }
    }

class ApplicationTest {
    @Test
    fun healthAnswersOk() =
        testApplication {
            application {
                module(koinModules = listOf(testModule))
            }

            assertEquals(HttpStatusCode.OK, client.get("/health").status)
        }
}
