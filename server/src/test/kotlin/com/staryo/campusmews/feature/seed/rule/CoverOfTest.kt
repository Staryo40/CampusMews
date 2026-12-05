package com.staryo.campusmews.feature.seed.rule

import com.staryo.campusmews.model.common.Box
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CoverOfTest {
    private val small = CoverCandidate("small.jpg", Box(0, 0, 10, 10), 100, 100)
    private val large = CoverCandidate("large.jpg", Box(0, 0, 60, 60), 100, 100)
    private val largeButWide = CoverCandidate("wide.jpg", Box(0, 0, 80, 80), 400, 100)

    @Test
    fun pickedPhotoWins() {
        assertEquals(small, coverOf(listOf(small, large), "small.jpg"))
    }

    @Test
    fun withoutAPickTheCatFillingMostOfTheFrameWins() {
        assertEquals(large, coverOf(listOf(small, large, largeButWide), null))
    }

    @Test
    fun aPickThatWasNotSeededFallsBack() {
        assertEquals(large, coverOf(listOf(small, large), "skipped.jpg"))
    }

    @Test
    fun noPhotosNoCover() {
        assertNull(coverOf(emptyList(), null))
    }
}
