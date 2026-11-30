package com.staryo.campusmews.common.image

import android.graphics.Bitmap
import coil3.Image
import coil3.toBitmap
import java.io.ByteArrayOutputStream

actual fun Image.toJpeg(): ByteArray? {
    val out = ByteArrayOutputStream()
    
    return if (toBitmap().compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)) out.toByteArray() else null
}
