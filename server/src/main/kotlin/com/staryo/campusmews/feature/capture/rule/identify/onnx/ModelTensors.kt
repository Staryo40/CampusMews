package com.staryo.campusmews.feature.capture.rule.identify.onnx

import com.staryo.campusmews.feature.common.rule.image.ResampleFilter
import com.staryo.campusmews.feature.common.rule.image.resize
import java.awt.image.BufferedImage

fun detectorInput(
    image: BufferedImage,
    info: DetectorInfo,
): FloatArray {
    val resized = resize(image, info.width, info.height, ResampleFilter.BILINEAR)

    return channelsFirst(resized, floatArrayOf(0f, 0f, 0f), floatArrayOf(1f, 1f, 1f))
}

fun embedderInput(
    crops: List<BufferedImage>,
    info: EmbedderInfo,
): FloatArray =
    crops
        .map {
            channelsFirst(it, info.mean, info.std)
        }.reduce { all, next -> all + next }

private fun channelsFirst(
    image: BufferedImage,
    mean: FloatArray,
    std: FloatArray,
): FloatArray {
    val w = image.width
    val h = image.height
    val pixels = image.getRGB(0, 0, w, h, null, 0, w)
    val out = FloatArray(3 * w * h)

    for (i in pixels.indices) {
        val rgb = pixels[i]
        out[i] = (((rgb shr 16) and 0xFF) / 255f - mean[0]) / std[0]
        out[w * h + i] = (((rgb shr 8) and 0xFF) / 255f - mean[1]) / std[1]
        out[2 * w * h + i] = ((rgb and 0xFF) / 255f - mean[2]) / std[2]
    }

    return out
}
