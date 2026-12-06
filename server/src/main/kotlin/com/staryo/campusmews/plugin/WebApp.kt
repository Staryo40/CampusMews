package com.staryo.campusmews.plugin

import io.ktor.server.http.content.staticFiles
import io.ktor.server.routing.Route
import java.io.File

fun Route.webApp() {
    val dir = System.getenv("WEB_DIR")?.takeIf { it.isNotBlank() } ?: return

    staticFiles("/", File(dir))
}
