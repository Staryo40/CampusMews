package com.staryo.campusmews.feature.common.rule.image

import java.awt.image.BufferedImage
import kotlin.math.roundToInt

fun fitWithin(
    image: BufferedImage,
    maxSide: Int,
): BufferedImage {
    val longest = maxOf(image.width, image.height)
    if (longest <= maxSide) return image

    val scale = maxSide.toDouble() / longest
    val width = (image.width * scale).roundToInt().coerceAtLeast(1)
    val height = (image.height * scale).roundToInt().coerceAtLeast(1)

    return resize(image, width, height, ResampleFilter.BICUBIC)
}
