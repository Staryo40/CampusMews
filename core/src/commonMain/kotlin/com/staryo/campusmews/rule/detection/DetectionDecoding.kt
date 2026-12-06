package com.staryo.campusmews.rule.detection

import com.staryo.campusmews.model.detection.Detection
import kotlin.math.exp

fun decodeDetections(
    logits: FloatArray,
    boxes: FloatArray,
    numClasses: Int,
    topK: Int,
): List<Detection> {
    val scores = FloatArray(logits.size) { 1f / (1f + exp(-logits[it])) }

    return scores.indices
        .sortedByDescending { scores[it] }
        .take(topK)
        .map { i ->
            val q = (i / numClasses) * 4
            val cx = boxes[q]
            val cy = boxes[q + 1]
            val w = boxes[q + 2]
            val h = boxes[q + 3]
            Detection(
                x1 = cx - w / 2,
                y1 = cy - h / 2,
                x2 = cx + w / 2,
                y2 = cy + h / 2,
                classId = i % numClasses,
                score = scores[i],
            )
        }
}
