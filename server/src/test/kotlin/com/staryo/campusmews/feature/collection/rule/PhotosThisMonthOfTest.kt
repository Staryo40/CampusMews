package com.staryo.campusmews.feature.collection.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class PhotosThisMonthOfTest {
    private val now = Instant.parse("2026-11-26T03:00:00Z")

    @Test
    fun monthStartsAtJakartaMidnightOnTheFirst() {
        val firstOfNovember = Instant.parse("2026-10-31T17:30:00Z")
        val lastOfOctober = Instant.parse("2026-10-31T16:30:00Z")
        
        assertEquals(1, photosThisMonthOf(listOf(firstOfNovember, lastOfOctober), now))
    }

    @Test
    fun sameMonthLastYearDoesntCount() {
        assertEquals(0, photosThisMonthOf(listOf(Instant.parse("2025-11-10T03:00:00Z")), now))
    }
}
