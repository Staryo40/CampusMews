package com.staryo.campusmews.common.image

import coil3.Image
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.size.Precision
import com.staryo.campusmews.common.ui.image.readablePixels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MAX_SIDE = 1024

// camera photos keep more detail for recognition, about what the Android camera takes
const val PHOTO_MAX_SIDE = 2048

// a smaller upright JPEG for uploading, or null when it isn't a picture we can read
suspend fun shrinkPicture(
    bytes: ByteArray,
    context: PlatformContext,
    maxSide: Int = MAX_SIDE,
): ByteArray? {
    val request =
        ImageRequest
            .Builder(context)
            .data(bytes)
            .size(maxSide, maxSide)
            .precision(Precision.INEXACT)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .readablePixels()
            .build()
    val image = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image ?: return null

    return withContext(Dispatchers.Default) { image.toJpeg() }
}

const val JPEG_QUALITY = 88

expect fun Image.toJpeg(): ByteArray?
