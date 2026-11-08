package com.staryo.catgo.feature.capture.rule.image

import com.staryo.catgo.feature.capture.rule.TestImages.BLUE
import com.staryo.catgo.feature.capture.rule.TestImages.RED
import com.staryo.catgo.feature.capture.rule.TestImages.image
import com.staryo.catgo.feature.capture.rule.TestImages.pixels
import com.staryo.catgo.model.common.Box
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CropImageTest {
    @Test
    fun cropsToBoxAndResizesToSquare() {
        val photo = image(40, 20) { x, y -> if (x in 10 until 30 && y in 5 until 15) RED else BLUE }
        val crop = cropAndResize(photo, Box(10, 5, 30, 15), 4)
        assertEquals(4, crop.width)
        assertEquals(4, crop.height)
        assertTrue(pixels(crop).all { it == RED })
    }
}
