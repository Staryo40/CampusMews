package com.staryo.campusmews.feature.capture.ui.component

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.staryo.campusmews.common.image.keptIn
import com.staryo.campusmews.common.ui.component.MilkyFilter
import kotlin.math.roundToInt

// draws part of a photo, moving from one crop to another as progress goes 0 → 1; milky at 0, clear at 1
class ZoomPainter(
    private val image: ImageBitmap,
    private val from: IntRect,
    private val to: IntRect,
    private val progress: Float,
) : Painter() {
    private val crop: IntRect =
        IntRect(
            IntOffset(lerp(from.left, to.left, progress), lerp(from.top, to.top, progress)),
            IntSize(lerp(from.width, to.width, progress), lerp(from.height, to.height, progress)),
        ).keptIn(IntSize(image.width, image.height))

    override val intrinsicSize: Size = Size(crop.width.toFloat(), crop.height.toFloat())

    override fun DrawScope.onDraw() {
        val target = IntSize(size.width.toInt(), size.height.toInt())
        drawImage(image, crop.topLeft, crop.size, dstSize = target)
        if (progress < 1f) drawImage(image, crop.topLeft, crop.size, dstSize = target, alpha = 1f - progress, colorFilter = MilkyFilter)
    }
}

private fun lerp(
    start: Int,
    stop: Int,
    fraction: Float,
): Int = (start + (stop - start) * fraction).roundToInt()
