package com.staryo.campusmews.common.ui.image

import coil3.intercept.Interceptor
import coil3.request.ImageResult

fun imageCacheKey(url: String): String = url.substringBefore('?')

internal object StableCacheKeys : Interceptor {
    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val url = chain.request.data as? String ?: return chain.proceed()
        val key = imageCacheKey(url)
        if (key == url) return chain.proceed()
        val request =
            chain.request
                .newBuilder()
                .memoryCacheKey(key)
                .diskCacheKey(key)
                .build()

        return chain.withRequest(request).proceed()
    }
}
