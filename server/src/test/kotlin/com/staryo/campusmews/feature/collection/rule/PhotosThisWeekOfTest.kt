package com.staryo.campusmews.feature.collection.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class PhotosThisWeekOfTest {
    // Thursday 26 Nov 2026, 10:00 in Jakarta
    private val now = Instant.parse("2026-11-26T03:00:00Z")

    @Test
    fun weekStartsOnMondayInJakarta() {
        val mondayJustAfterMidnight = Instant.parse("2026-11-22T17:30:00Z")
        val sundayJustBeforeMidnight = Instant.parse("2026-11-22T16:30:00Z")
        val mondayMorning = Instant.parse("2026-11-23T01:00:00Z")
        
        assertEquals(2, photosThisWeekOf(listOf(mondayJustAfterMidnight, sundayJustBeforeMidnight, mondayMorning), now))
    }

    @Test
    fun laterPhotosDontCount() {
        assertEquals(0, photosThisWeekOf(listOf(Instant.parse("2026-11-27T03:00:00Z")), now))
    }
}
