package com.staryo.campusmews

import com.staryo.campusmews.di.serverModule
import com.staryo.campusmews.plugin.configureErrorResponses
import com.staryo.campusmews.plugin.configureRouting
import com.staryo.campusmews.plugin.configureSecurity
import com.staryo.campusmews.plugin.configureSerialization
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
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
    configureRouting()
}