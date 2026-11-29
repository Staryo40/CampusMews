package com.staryo.campusmews.feature.capture.rule.reveal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class TimesMetOfTest {
    private val firstPhoto = Instant.parse("2026-10-20T03:00:00Z")

    @Test
    fun firstPhotoIsDayOne() {
        assertEquals(TimesMet(days = 1, againToday = false), timesMetOf(listOf(firstPhoto), firstPhoto))
    }

    @Test
    fun secondPhotoSameDayIsAgainToday() {
        val second = Instant.parse("2026-10-20T03:05:00Z")
        
        assertEquals(TimesMet(days = 1, againToday = true), timesMetOf(listOf(firstPhoto, second), second))
    }

    @Test
    fun photoOnAnotherDayCountsAnotherDay() {
        val nextDay = Instant.parse("2026-10-21T03:00:00Z")
        
        assertEquals(TimesMet(days = 2, againToday = false), timesMetOf(listOf(firstPhoto, nextDay), nextDay))
    }

    @Test
    fun laterPhotosDontCount() {
        val later = Instant.parse("2026-10-25T03:00:00Z")
        
        assertEquals(TimesMet(days = 1, againToday = false), timesMetOf(listOf(firstPhoto, later), firstPhoto))
    }

    @Test
    fun dayChangesAtJakartaMidnight() {
        val lateEvening = Instant.parse("2026-10-20T16:30:00Z")
        val afterMidnight = Instant.parse("2026-10-20T17:30:00Z")
        
        assertEquals(TimesMet(days = 2, againToday = false), timesMetOf(listOf(lateEvening, afterMidnight), afterMidnight))
    }

    @Test
    fun photoMissingFromListStillCountsItsDay() {
        val nextDay = Instant.parse("2026-10-21T03:00:00Z")
        
        assertEquals(TimesMet(days = 2, againToday = false), timesMetOf(listOf(firstPhoto), nextDay))
    }
}
