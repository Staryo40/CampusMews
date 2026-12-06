package com.staryo.campusmews.rule.detection

import kotlin.test.Test
import kotlin.test.assertEquals

class DetectionDecodingTest {
    private val boxes =
        floatArrayOf(
            0.5f,
            0.5f,
            0.2f,
            0.4f,
            0.2f,
            0.2f,
            0.1f,
            0.1f,
        )

    @Test
    fun convertsCenterBoxToCorners() {
        val top = decodeDetections(floatArrayOf(10f, -10f, -10f, -10f), boxes, numClasses = 2, topK = 1).single()
        assertEquals(0.4f, top.x1, 1e-6f)
        assertEquals(0.3f, top.y1, 1e-6f)
        assertEquals(0.6f, top.x2, 1e-6f)
        assertEquals(0.7f, top.y2, 1e-6f)
    }

    @Test
    fun appliesSigmoidToLogits() {
        val top = decodeDetections(floatArrayOf(0f, -10f, -10f, -10f), boxes, numClasses = 2, topK = 1).single()
        assertEquals(0.5f, top.score, 1e-6f)
    }

    @Test
    fun mapsIndexToQueryAndClass() {
        val top = decodeDetections(floatArrayOf(-10f, -10f, -10f, 10f), boxes, numClasses = 2, topK = 1).single()
        assertEquals(1, top.classId)
        assertEquals(0.15f, top.x1, 1e-6f)
    }

    @Test
    fun keepsOnlyTopKByScore() {
        val result = decodeDetections(floatArrayOf(1f, 4f, 3f, 2f), boxes, numClasses = 2, topK = 2)
        assertEquals(2, result.size)
        assertEquals(listOf(1, 0), result.map { it.classId })
        assertEquals(0.4f, result[0].x1, 1e-6f)
        assertEquals(0.15f, result[1].x1, 1e-6f)
    }
}
