package com.staryo.campusmews.rule.detection

import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.rule.detection.DetectionFixtures.detection
import kotlin.test.Test
import kotlin.test.assertEquals

class CropBoxTest {
    @Test
    fun scalesToPixels() {
        val box = cropBox(detection(0.1f, 0.2f, 0.5f, 0.6f), imageWidth = 1000, imageHeight = 500, margin = 0f)
        assertEquals(Box(100, 100, 500, 300), box)
    }

    @Test
    fun marginGrowsEachSide() {
        val box = cropBox(detection(0.1f, 0.2f, 0.5f, 0.6f), imageWidth = 1000, imageHeight = 500, margin = 0.1f)
        assertEquals(Box(60, 80, 540, 320), box)
    }

    @Test
    fun marginIsClippedToImage() {
        val box = cropBox(detection(0f, 0f, 1f, 1f), imageWidth = 100, imageHeight = 100, margin = 0.1f)
        assertEquals(Box(0, 0, 100, 100), box)
    }

    @Test
    fun pointDetectionKeepsAPixel() {
        val box = cropBox(detection(0.5f, 0.5f, 0.5f, 0.5f), imageWidth = 100, imageHeight = 100, margin = 0f)
        assertEquals(Box(50, 50, 51, 51), box)
    }

    @Test
    fun detectionPastTheEdgeStaysInside() {
        val box = cropBox(detection(1.2f, 1.2f, 1.5f, 1.5f), imageWidth = 100, imageHeight = 100, margin = 0f)
        assertEquals(Box(99, 99, 100, 100), box)
    }
}
