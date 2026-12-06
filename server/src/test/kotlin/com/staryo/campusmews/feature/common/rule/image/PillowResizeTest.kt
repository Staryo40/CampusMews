package com.staryo.campusmews.feature.common.rule.image

import com.staryo.campusmews.feature.common.rule.TestImages.image
import com.staryo.campusmews.feature.common.rule.TestImages.pixels
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PillowResizeTest {
    private val gradient = image(8, 6) { x, y -> ((x * 30) shl 16) or ((y * 40) shl 8) or (((x * 7 + y * 13) % 11) * 23) }

    @Test
    fun bilinearDownscaleMatchesPillow() {
        val expected = listOf(0x213267, 0x69327C, 0xB1326C, 0x219671, 0x699677, 0xB19671)
        assertEquals(expected, pixels(resize(gradient, 3, 2, ResampleFilter.BILINEAR)))
    }

    @Test
    fun bicubicDownscaleMatchesPillow() {
        val expected = listOf(0x1B2D62, 0x692D80, 0xB72D6D, 0x1B9B74, 0x699B76, 0xB79B6E)
        assertEquals(expected, pixels(resize(gradient, 3, 2, ResampleFilter.BICUBIC)))
    }

    @Test
    fun bicubicUpscaleMatchesPillow() {
        val expected =
            listOf(
                0x0A003C,
                0x38007D,
                0x6900B7,
                0x9A0064,
                0xC8009F,
                0x0A105B,
                0x38107E,
                0x69108C,
                0x9A1059,
                0xC8107B,
                0x0A2F6D,
                0x382F78,
                0x692F6B,
                0x9A2F58,
                0xC82F60,
                0x0A4939,
                0x384960,
                0x69499B,
                0x9A497B,
                0xC8498B,
                0x0A6444,
                0x386482,
                0x696475,
                0x9A6485,
                0xC86458,
                0x0A7F6A,
                0x387F90,
                0x697F4B,
                0x9A7F90,
                0xC87F23,
                0x0A998C,
                0x38993A,
                0x69996B,
                0x9A99B8,
                0xC89948,
                0x0AB8AF,
                0x38B841,
                0x69B88B,
                0x9AB881,
                0xC8B86F,
                0x0ACBC5,
                0x38CB60,
                0x69CB9E,
                0x9ACB45,
                0xC8CB87,
            )
        assertEquals(expected, pixels(resize(gradient, 5, 9, ResampleFilter.BICUBIC)))
    }

    @Test
    fun sameSizeIsUnchanged() {
        assertEquals(pixels(gradient), pixels(resize(gradient, 8, 6, ResampleFilter.BICUBIC)))
    }

    @Test
    fun uniformColorStaysUniform() {
        val grey = image(10, 10) { _, _ -> 0x808080 }
        assertTrue(pixels(resize(grey, 3, 3, ResampleFilter.BICUBIC)).all { it == 0x808080 })
    }
}
