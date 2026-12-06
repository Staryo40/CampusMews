package com.staryo.campusmews.common.ui.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.compose.asPainter
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.staryo.campusmews.common.image.paddedCropOf
import com.staryo.campusmews.model.common.Box
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

private const val CROP_PIXELS = 160
private const val CROPS_KEPT = 100

private data class CropKey(
    val image: String,
    val box: Box,
)

private val crops = LinkedHashMap<CropKey, ImageBitmap>()

// a full-size photo is big, so only one is decoded at a time
private val decoding = Semaphore(1)

// a small square round the cat, or null until it's ready; its box is in the full-size photo's pixels,
// so that photo is decoded once and only the crop is kept
@Composable
fun rememberCatCrop(
    url: String,
    box: Box,
): Painter? {
    val context = LocalPlatformContext.current
    val key = remember(url, box) { CropKey(imageCacheKey(url), box) }
    var crop by remember(key) { mutableStateOf(crops[key]) }

    LaunchedEffect(key) {
        if (crop == null) crop = decoding.withPermit { crops[key] ?: cropOf(key, url, context) }
    }

    return crop?.let { remember(it) { BitmapPainter(it) } }
}

private suspend fun cropOf(
    key: CropKey,
    url: String,
    context: PlatformContext,
): ImageBitmap? {
    val request =
        ImageRequest
            .Builder(context)
            .data(url)
            .size(coil3.size.Size.ORIGINAL)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .readablePixels()
            .build()
    val image = (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.image ?: return null
    val source =
        CropPainter(image.asPainter(context, FilterQuality.Medium), paddedCropOf(key.box, IntSize(image.width, image.height), aspect = 1f))
    val bitmap = ImageBitmap(CROP_PIXELS, CROP_PIXELS)
    val side = Size(CROP_PIXELS.toFloat(), CROP_PIXELS.toFloat())

    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), side) {
        with(source) { draw(side) }
    }
    crops[key] = bitmap
    if (crops.size > CROPS_KEPT) crops.remove(crops.keys.first())

    return bitmap
}
