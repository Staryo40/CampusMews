package com.staryo.campusmews.feature.common.rule.image

import com.staryo.campusmews.feature.common.rule.TestImages.BLUE
import com.staryo.campusmews.feature.common.rule.TestImages.image
import java.awt.image.BufferedImage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class FitWithinTest {
    @Test
    fun landscapeShrinksToTheLongSide() {
        assertSize(512, 384, fitWithin(plain(1600, 1200), 512))
    }

    @Test
    fun portraitShrinksToTheLongSide() {
        assertSize(384, 512, fitWithin(plain(1200, 1600), 512))
    }

    @Test
    fun squareShrinksToTheLimit() {
        assertSize(512, 512, fitWithin(plain(2000, 2000), 512))
    }

    @Test
    fun smallImageIsReturnedUnchanged() {
        val small = plain(300, 200)

        assertSame(small, fitWithin(small, 512))
    }

    @Test
    fun thinImageKeepsAtLeastOnePixel() {
        assertSize(512, 1, fitWithin(plain(3000, 2), 512))
    }

    private fun plain(
        width: Int,
        height: Int,
    ): BufferedImage = image(width, height) { _, _ -> BLUE }

    private fun assertSize(
        width: Int,
        height: Int,
        image: BufferedImage,
    ) {
        assertEquals(width to height, image.width to image.height)
    }
}
