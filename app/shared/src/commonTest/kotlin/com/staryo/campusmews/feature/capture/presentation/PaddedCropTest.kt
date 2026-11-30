package com.staryo.campusmews.feature.capture.presentation

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.staryo.campusmews.model.common.Box
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaddedCropTest {
    private val photo = IntSize(3000, 4000)

    @Test
    fun cropIsThreeByFourAndHoldsTheCatWithRoom() {
        val crop = paddedCropOf(Box(1000, 1500, 1600, 2100), photo)

        assertEquals(3f / 4f, crop.width.toFloat() / crop.height, 0.01f)
        assertTrue(crop.left <= 1000 - 180 && crop.right >= 1600 + 180)
        assertTrue(crop.top <= 1500 - 180 && crop.bottom >= 2100 + 180)
    }

    @Test
    fun catAtTheEdgeKeepsTheCropInsideThePhoto() {
        val crop = paddedCropOf(Box(0, 0, 500, 400), photo)

        assertTrue(crop.left >= 0 && crop.top >= 0)
        assertTrue(crop.right <= photo.width && crop.bottom <= photo.height)
    }

    @Test
    fun catFillingThePhotoShrinksToFit() {
        val landscape = IntSize(4000, 3000)
        val crop = paddedCropOf(Box(0, 0, 4000, 3000), landscape)

        assertTrue(crop.width <= landscape.width && crop.height <= landscape.height)
        assertEquals(3f / 4f, crop.width.toFloat() / crop.height, 0.01f)
    }

    @Test
    fun centreCropOfALandscapePhotoIsItsMiddle() {
        assertEquals(IntRect(IntOffset(1438, 0), IntSize(1125, 1500)), centreCropOf(IntSize(4000, 1500)))
    }

    @Test
    fun landscapeAspectGivesAFourByThreeCrop() {
        val crop = paddedCropOf(Box(1000, 800, 1600, 1200), IntSize(4000, 3000), LANDSCAPE_ASPECT)

        assertEquals(4f / 3f, crop.width.toFloat() / crop.height, 0.01f)
    }

    @Test
    fun heroFollowsThePhotosOrientation() {
        assertEquals(LANDSCAPE_ASPECT, heroAspectOf(IntSize(1280, 720)))
        assertEquals(PORTRAIT_ASPECT, heroAspectOf(IntSize(720, 1280)))
    }
}
