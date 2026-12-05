package com.staryo.campusmews.common.image

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.staryo.campusmews.model.common.Box
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// room kept round the cat on each side, as a share of its box
private const val PADDING = 0.3f
// the polaroid: 3:4 upright, 4:3 for a landscape photo
const val PORTRAIT_ASPECT = 3f / 4f
const val LANDSCAPE_ASPECT = 4f / 3f

// the cat's box with room round it, widened to the aspect and kept inside the photo
fun paddedCropOf(box: Box, image: IntSize, aspect: Float = PORTRAIT_ASPECT): IntRect {
    val width = (box.x2 - box.x1) * (1 + 2 * PADDING)
    val height = (box.y2 - box.y1) * (1 + 2 * PADDING)
    var cropWidth = max(width, height * aspect)
    var cropHeight = cropWidth / aspect
    val fit = min(1f, min(image.width / cropWidth, image.height / cropHeight))
    cropWidth *= fit
    cropHeight *= fit
    
    val left = ((box.x1 + box.x2) / 2f - cropWidth / 2).coerceIn(0f, max(0f, image.width - cropWidth))
    val top = ((box.y1 + box.y2) / 2f - cropHeight / 2).coerceIn(0f, max(0f, image.height - cropHeight))
    
    return IntRect(IntOffset(left.roundToInt(), top.roundToInt()), IntSize(cropWidth.roundToInt(), cropHeight.roundToInt())).keptIn(image)
}

// the middle of the whole photo at the aspect, as the waiting polaroid shows it
fun centreCropOf(image: IntSize, aspect: Float = PORTRAIT_ASPECT): IntRect {
    val width = min(image.width.toFloat(), image.height * aspect)
    val height = width / aspect
    
    return IntRect(
        IntOffset(((image.width - width) / 2).roundToInt(), ((image.height - height) / 2).roundToInt()),
        IntSize(width.roundToInt(), height.roundToInt()),
    ).keptIn(image)
}

fun IntRect.keptIn(image: IntSize): IntRect {
    val keptWidth = width.coerceIn(1, max(1, image.width))
    val keptHeight = height.coerceIn(1, max(1, image.height))

    return IntRect(
        IntOffset(left.coerceIn(0, max(0, image.width - keptWidth)), top.coerceIn(0, max(0, image.height - keptHeight))),
        IntSize(keptWidth, keptHeight),
    )
}

fun heroAspectOf(image: IntSize): Float = if (image.width > image.height) LANDSCAPE_ASPECT else PORTRAIT_ASPECT
