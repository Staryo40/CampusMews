package com.staryo.campusmews.common.image

import coil3.Image
import coil3.toBitmap
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image as SkiaImage

actual fun Image.toJpeg(): ByteArray? =
    SkiaImage.makeFromBitmap(toBitmap()).encodeToData(EncodedImageFormat.JPEG, JPEG_QUALITY)?.bytes
