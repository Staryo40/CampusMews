package com.staryo.campusmews.feature.capture.rule.identify.onnx

import com.staryo.campusmews.feature.common.rule.TestImages.image
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class ModelTensorsTest {
    private val detector = DetectorInfo("d", "pixel_values", width = 2, height = 1, numClasses = 80, topK = 300)
    private val embedder =
        EmbedderInfo(
            name = "e",
            inputName = "pixel_values",
            size = 1,
            mean = floatArrayOf(0.5f, 0.5f, 0.5f),
            std = floatArrayOf(0.5f, 0.25f, 0.5f),
            dim = 1024,
        )

    @Test
    fun detectorInputIsChannelsFirstDividedBy255() {
        val input = detectorInput(image(2, 1) { x, _ -> if (x == 0) 0xFF0000 else 0x0000FF }, detector)
        assertContentEquals(floatArrayOf(1f, 0f, 0f, 0f, 0f, 1f), input)
    }

    @Test
    fun embedderInputNormalizesWithMeanAndStd() {
        val input = embedderInput(listOf(image(1, 1) { _, _ -> 0xFF0000 }), embedder)
        assertEquals(1f, input[0], 1e-6f)
        assertEquals(-2f, input[1], 1e-6f)
        assertEquals(-1f, input[2], 1e-6f)
    }

    @Test
    fun embedderInputConcatenatesCrops() {
        val crop = image(1, 1) { _, _ -> 0x808080 }
        assertEquals(6, embedderInput(listOf(crop, crop), embedder).size)
    }
}
