package com.staryo.catgo

import com.staryo.catgo.di.serverModule
import com.staryo.catgo.plugin.configureErrorResponses
import com.staryo.catgo.plugin.configureSecurity
import com.staryo.catgo.plugin.configureSerialization
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.core.module.Module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun main() {
    embeddedServer(
        Netty, 
        port = System.getenv("PORT")?.toInt() ?: 8080, 
        host = "0.0.0.0", 
        module = Application::module
    ).start(wait = true)
}

fun Application.module(koinModules: List<Module> = listOf(serverModule)) {
    install(Koin) {
        slf4jLogger()
        modules(koinModules)
    }
    configureSerialization()
    configureErrorResponses()
    configureSecurity()
    routing {
        get("/health") {
            call.respond(HttpStatusCode.OK)
        }
    }
}