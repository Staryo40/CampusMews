package com.staryo.catgo.plugin

import com.staryo.catgo.config.ImageStoreKind
import com.staryo.catgo.config.StorageConfig
import io.ktor.server.http.content.staticFiles
import io.ktor.server.routing.Route
import org.koin.ktor.ext.get

fun Route.localImages() {
    val config = get<StorageConfig>()
    if (config.kind == ImageStoreKind.LOCAL) staticFiles("/images", config.imageDir.toFile())
}
