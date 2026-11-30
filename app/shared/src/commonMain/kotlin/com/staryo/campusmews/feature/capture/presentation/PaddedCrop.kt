package com.staryo.campusmews.feature.capture.presentation

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.staryo.campusmews.model.common.Box
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// room kept round the cat on each side, as a share of its box
private const val PADDING = 0.3f
// the polaroid's 3:4
private const val ASPECT = 3f / 4f

// the cat's box with room round it, widened to 3:4 and kept inside the photo
fun paddedCropOf(box: Box, image: IntSize): IntRect {
    val width = (box.x2 - box.x1) * (1 + 2 * PADDING)
    val height = (box.y2 - box.y1) * (1 + 2 * PADDING)
    var cropWidth = max(width, height * ASPECT)
    var cropHeight = cropWidth / ASPECT
    val fit = min(1f, min(image.width / cropWidth, image.height / cropHeight))
    cropWidth *= fit
    cropHeight *= fit
    val left = ((box.x1 + box.x2) / 2f - cropWidth / 2).coerceIn(0f, image.width - cropWidth)
    val top = ((box.y1 + box.y2) / 2f - cropHeight / 2).coerceIn(0f, image.height - cropHeight)
    
    return IntRect(IntOffset(left.roundToInt(), top.roundToInt()), IntSize(cropWidth.roundToInt(), cropHeight.roundToInt()))
}

// the middle 3:4 of the whole photo, as the waiting polaroid shows it
fun centreCropOf(image: IntSize): IntRect {
    val width = min(image.width.toFloat(), image.height * ASPECT)
    val height = width / ASPECT
    
    return IntRect(
        IntOffset(((image.width - width) / 2).roundToInt(), ((image.height - height) / 2).roundToInt()),
        IntSize(width.roundToInt(), height.roundToInt()),
    )
}
