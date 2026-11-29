package com.staryo.campusmews.feature.common.rule

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class CampusDateOfTest {
    @Test
    fun lateUtcEveningIsTheNextDayInJakarta() {
        assertEquals(LocalDate.of(2026, 10, 21), campusDateOf(Instant.parse("2026-10-20T17:30:00Z")))
    }

    @Test
    fun earlyUtcIsTheSameDayInJakarta() {
        assertEquals(LocalDate.of(2026, 10, 20), campusDateOf(Instant.parse("2026-10-20T03:00:00Z")))
    }
}
