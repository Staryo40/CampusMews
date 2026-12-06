package com.staryo.campusmews.rule.detection

import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.detection.Detection
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

fun cropBox(
    detection: Detection,
    imageWidth: Int,
    imageHeight: Int,
    margin: Float,
): Box {
    val x1 = detection.x1 * imageWidth
    val y1 = detection.y1 * imageHeight
    val x2 = detection.x2 * imageWidth
    val y2 = detection.y2 * imageHeight
    val dx = (x2 - x1) * margin
    val dy = (y2 - y1) * margin
    // at least a pixel wide and tall, and inside the image
    val left = max(0f, x1 - dx).roundToInt().coerceAtMost(imageWidth - 1)
    val top = max(0f, y1 - dy).roundToInt().coerceAtMost(imageHeight - 1)

    return Box(
        x1 = left,
        y1 = top,
        x2 = min(imageWidth.toFloat(), x2 + dx).roundToInt().coerceIn(left + 1, imageWidth),
        y2 = min(imageHeight.toFloat(), y2 + dy).roundToInt().coerceIn(top + 1, imageHeight),
    )
}
