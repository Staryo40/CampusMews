package com.staryo.campusmews.feature.common.rule.image

import com.staryo.campusmews.feature.common.rule.TestImages.isRed
import com.staryo.campusmews.feature.common.rule.TestImages.jpeg
import com.staryo.campusmews.feature.common.rule.TestImages.jpegWithOrientation
import com.staryo.campusmews.feature.common.rule.TestImages.redTopLeftQuadrant
import java.awt.image.BufferedImage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class ImageLoadingTest {
    private fun redCorner(image: BufferedImage): String {
        val left = image.width / 4
        val right = image.width * 3 / 4
        val top = image.height / 4
        val bottom = image.height * 3 / 4
        return when {
            isRed(image.getRGB(left, top)) -> "top-left"
            isRed(image.getRGB(right, top)) -> "top-right"
            isRed(image.getRGB(left, bottom)) -> "bottom-left"
            isRed(image.getRGB(right, bottom)) -> "bottom-right"
            else -> "none"
        }
    }

    @Test
    fun imageWithoutTagIsUnchanged() {
        val image = loadUprightImage(jpeg(redTopLeftQuadrant()))
        assertEquals(32, image.width)
        assertEquals(64, image.height)
        assertEquals("top-left", redCorner(image))
    }

    @Test
    fun orientationTwoMirrors() {
        assertEquals("top-right", redCorner(loadUprightImage(jpegWithOrientation(redTopLeftQuadrant(), 2))))
    }

    @Test
    fun orientationThreeTurnsHalfway() {
        assertEquals("bottom-right", redCorner(loadUprightImage(jpegWithOrientation(redTopLeftQuadrant(), 3))))
    }

    @Test
    fun orientationSixTurnsClockwise() {
        val image = loadUprightImage(jpegWithOrientation(redTopLeftQuadrant(), 6))
        assertEquals(64, image.width)
        assertEquals(32, image.height)
        assertEquals("top-right", redCorner(image))
    }

    @Test
    fun orientationEightTurnsCounterClockwise() {
        val image = loadUprightImage(jpegWithOrientation(redTopLeftQuadrant(), 8))
        assertEquals(64, image.width)
        assertEquals("bottom-left", redCorner(image))
    }

    @Test
    fun unsupportedBytesThrow() {
        assertFails { loadUprightImage(byteArrayOf(1, 2, 3)) }
    }
}
