package com.staryo.campusmews.plugin

import com.staryo.campusmews.config.ImageStoreKind
import com.staryo.campusmews.config.StorageConfig
import io.ktor.server.http.content.staticFiles
import io.ktor.server.routing.Route
import org.koin.ktor.ext.get

fun Route.localImages() {
    val config = get<StorageConfig>()
    if (config.kind == ImageStoreKind.LOCAL) staticFiles("/images", config.imageDir.toFile())
}
