package com.staryo.catgo.plugin

import com.staryo.catgo.config.CaptureConfig
import io.ktor.server.http.content.staticFiles
import io.ktor.server.routing.Route
import org.koin.ktor.ext.get

fun Route.localImages() {
    staticFiles("/images", get<CaptureConfig>().imageDir.toFile())
}
