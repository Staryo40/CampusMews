package com.staryo.campusmews.feature.cat.presentation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

class LastSeenTest {
    private val now = Instant.parse("2026-11-30T05:00:00Z")

    @Test
    fun earlierTheSameCampusDayIsToday() {
        assertEquals(LastSeen.Today, lastSeenOf(now - 3.hours, now))
    }

    @Test
    fun thePreviousCampusDayIsYesterday() {
        assertEquals(LastSeen.Yesterday, lastSeenOf(now - 1.days, now))
    }

    @Test
    fun aFewDaysBackCountsTheDays() {
        assertEquals(LastSeen.DaysAgo(2), lastSeenOf(now - 2.days, now))
        assertEquals(LastSeen.DaysAgo(13), lastSeenOf(now - 13.days, now))
    }

    @Test
    fun twoWeeksOrMoreGivesTheDate() {
        val at = now - 14.days
        assertEquals(LastSeen.On(at), lastSeenOf(at, now))
    }
}
