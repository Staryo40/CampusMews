package com.staryo.campusmews.feature.common.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class DaysMetOfTest {
    @Test
    fun countsEveryDayUpToTheLatestPhoto() {
        val photos =
            listOf(Instant.parse("2026-11-20T03:00:00Z"), Instant.parse("2026-11-20T04:00:00Z"), Instant.parse("2026-11-22T03:00:00Z"))

        assertEquals(2, daysMetOf(photos))
    }

    @Test
    fun noPhotosIsZeroDays() {
        assertEquals(0, daysMetOf(emptyList()))
    }
}
