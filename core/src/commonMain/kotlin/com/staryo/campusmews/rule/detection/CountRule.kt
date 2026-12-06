package com.staryo.campusmews.rule.detection

import com.staryo.campusmews.model.detection.Detection
import com.staryo.campusmews.model.detection.DetectionSettings
import kotlin.math.max
import kotlin.math.min

fun countDetections(
    accepted: List<Detection>,
    settings: DetectionSettings,
): List<Detection> = keepRelativelyConfident(applyPartRule(accepted, settings.partContain), settings.relConf)

private fun applyPartRule(
    boxes: List<Detection>,
    partContain: Float,
): List<Detection> {
    val indices = boxes.indices
    val multiCat = indices.filter { j -> indices.count { k -> isInside(boxes, k, j, partContain) } >= 2 }.toSet()

    return indices
        .filter { k -> k !in multiCat && indices.none { j -> j !in multiCat && isInside(boxes, k, j, partContain) } }
        .map { boxes[it] }
}

private fun isInside(
    boxes: List<Detection>,
    k: Int,
    j: Int,
    partContain: Float,
): Boolean = j != k && area(boxes[j]) >= area(boxes[k]) && containedShare(boxes[k], boxes[j]) >= partContain

private fun keepRelativelyConfident(
    boxes: List<Detection>,
    relConf: Float,
): List<Detection> {
    val best = boxes.maxOfOrNull { it.score } ?: return emptyList()

    return boxes.filter { it.score >= relConf * best }
}

private fun area(b: Detection): Float = (b.x2 - b.x1) * (b.y2 - b.y1)

private fun containedShare(
    a: Detection,
    b: Detection,
): Float {
    val w = max(0f, min(a.x2, b.x2) - max(a.x1, b.x1))
    val h = max(0f, min(a.y2, b.y2) - max(a.y1, b.y1))

    return w * h / area(a)
}
