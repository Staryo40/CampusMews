package com.staryo.campusmews.common.ui.image

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.staryo.campusmews.common.network.httpEngine
import io.ktor.client.HttpClient

// photos come from the image store by plain URL, so they get their own client without the API's base URL or token
fun campusImageLoader(context: PlatformContext): ImageLoader =
    ImageLoader
        .Builder(context)
        .components {
            add(StableCacheKeys)
            add(KtorNetworkFetcherFactory(httpClient = { HttpClient(httpEngine()) }))
        }.build()
