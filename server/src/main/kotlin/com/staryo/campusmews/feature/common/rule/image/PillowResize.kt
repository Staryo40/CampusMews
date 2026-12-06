package com.staryo.campusmews.feature.common.rule.image

import java.awt.image.BufferedImage
import kotlin.math.ceil

// Pillow uses 8-bit pixels with fixed-point weights
private const val PRECISION_BITS = 22

fun resize(
    image: BufferedImage,
    width: Int,
    height: Int,
    filter: ResampleFilter,
): BufferedImage {
    val source = image.getRGB(0, 0, image.width, image.height, null, 0, image.width)
    val horizontal =
        if (width != image.width) {
            resampleRows(source, image.width, image.height, width, filter)
        } else {
            source
        }

    val vertical =
        if (height != image.height) {
            resampleColumns(horizontal, width, image.height, height, filter)
        } else {
            horizontal
        }

    val out = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
    out.setRGB(0, 0, width, height, vertical, 0, width)

    return out
}

private class Coefficients(
    val bounds: IntArray,
    val weights: IntArray,
    val kernelSize: Int,
)

private fun resampleRows(
    pixels: IntArray,
    inWidth: Int,
    height: Int,
    outWidth: Int,
    filter: ResampleFilter,
): IntArray {
    val c = coefficients(inWidth, outWidth, filter)
    val out = IntArray(outWidth * height)
    for (y in 0 until height) {
        for (x in 0 until outWidth) {
            val min = c.bounds[x * 2]
            val count = c.bounds[x * 2 + 1]
            out[y * outWidth + x] = weightedPixel(count) { i -> pixels[y * inWidth + min + i] to c.weights[x * c.kernelSize + i] }
        }
    }
    return out
}

private fun resampleColumns(
    pixels: IntArray,
    width: Int,
    inHeight: Int,
    outHeight: Int,
    filter: ResampleFilter,
): IntArray {
    val c = coefficients(inHeight, outHeight, filter)
    val out = IntArray(width * outHeight)
    for (y in 0 until outHeight) {
        val min = c.bounds[y * 2]
        val count = c.bounds[y * 2 + 1]
        for (x in 0 until width) {
            out[y * width + x] = weightedPixel(count) { i -> pixels[(min + i) * width + x] to c.weights[y * c.kernelSize + i] }
        }
    }
    return out
}

private inline fun weightedPixel(
    count: Int,
    sample: (Int) -> Pair<Int, Int>,
): Int {
    var r = 1 shl (PRECISION_BITS - 1)
    var g = r
    var b = r
    for (i in 0 until count) {
        val (rgb, k) = sample(i)
        r += ((rgb shr 16) and 0xFF) * k
        g += ((rgb shr 8) and 0xFF) * k
        b += (rgb and 0xFF) * k
    }
    return (clip8(r) shl 16) or (clip8(g) shl 8) or clip8(b)
}

private fun clip8(value: Int): Int = (value shr PRECISION_BITS).coerceIn(0, 255)

private fun coefficients(
    inSize: Int,
    outSize: Int,
    filter: ResampleFilter,
): Coefficients {
    val scale = inSize.toDouble() / outSize
    val filterScale = maxOf(scale, 1.0)
    val support = filter.support * filterScale
    val kernelSize = ceil(support).toInt() * 2 + 1
    val bounds = IntArray(outSize * 2)
    val weights = IntArray(outSize * kernelSize)
    for (xx in 0 until outSize) {
        val center = (xx + 0.5) * scale
        val min = maxOf((center - support + 0.5).toInt(), 0)
        val max = minOf((center + support + 0.5).toInt(), inSize) - min
        val raw = DoubleArray(max) { x -> kernel(filter, (x + min - center + 0.5) / filterScale) }
        val total = raw.sum()
        for (x in 0 until max) {
            val w = if (total != 0.0) raw[x] / total else raw[x]
            weights[xx * kernelSize + x] = (if (w < 0) -0.5 else 0.5).plus(w * (1 shl PRECISION_BITS)).toInt()
        }
        bounds[xx * 2] = min
        bounds[xx * 2 + 1] = max
    }
    return Coefficients(bounds, weights, kernelSize)
}

private fun kernel(
    filter: ResampleFilter,
    value: Double,
): Double {
    val x = if (value < 0) -value else value
    return when (filter) {
        ResampleFilter.BILINEAR -> if (x < 1.0) 1.0 - x else 0.0
        ResampleFilter.BICUBIC -> bicubic(x)
    }
}

private fun bicubic(x: Double): Double {
    val a = -0.5
    return when {
        x < 1.0 -> ((a + 2.0) * x - (a + 3.0)) * x * x + 1
        x < 2.0 -> (((x - 5) * x + 8) * x - 4) * a
        else -> 0.0
    }
}
