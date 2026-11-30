package com.staryo.campusmews.common.time

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class CampusTimeTest {
    @Test
    fun utcMorningIsTheSameCampusDayLater() {
        assertEquals(CampusDateTime(2026, 11, 24, 12, 36), campusDateTimeOf(Instant.parse("2026-11-24T05:36:00Z")))
    }

    @Test
    fun lateUtcEveningIsTheNextCampusDay() {
        assertEquals(CampusDateTime(2027, 1, 1, 6, 5), campusDateTimeOf(Instant.parse("2026-12-31T23:05:00Z")))
    }

    @Test
    fun leapDayIsKept() {
        assertEquals(CampusDateTime(2028, 2, 29, 7, 0), campusDateTimeOf(Instant.parse("2028-02-29T00:00:00Z")))
    }

    @Test
    fun sameCampusDayIsZeroDaysApart() {
        assertEquals(0, campusDaysBetween(Instant.parse("2026-11-23T17:30:00Z"), Instant.parse("2026-11-24T16:59:00Z")))
    }

    @Test
    fun campusMidnightStartsTheNextDay() {
        assertEquals(1, campusDaysBetween(Instant.parse("2026-11-24T16:59:00Z"), Instant.parse("2026-11-24T17:00:00Z")))
    }
}
