package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.feature.account.sampleEntry
import com.staryo.campusmews.feature.cat.api.sampleCat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class HistorySectionsTest {
    private val gary = sampleCat().copy(id = Uuid.fromLongs(0, 1), displayName = "Gary")
    private val abu = sampleCat().copy(id = Uuid.fromLongs(0, 2), displayName = "Abu")
    private val bubu = sampleCat().copy(id = Uuid.fromLongs(0, 3), displayName = "Bubu")

    // Wednesday 25 Nov 2026, 19:00 on campus
    private val wednesday = Instant.parse("2026-11-25T12:00:00Z")

    @Test
    fun todayThenThisWeekThenMonthsNewestFirst() {
        val history =
            listOf(
                sampleEntry(1, "2026-10-20T09:00:00Z"),
                sampleEntry(2, "2026-11-23T09:00:00Z"),
                sampleEntry(3, "2026-11-25T05:00:00Z"),
                sampleEntry(4, "2026-11-22T09:00:00Z"),
            )

        val sections = historySectionsOf(history, wednesday)

        assertEquals(
            listOf(HistoryHeader.Today, HistoryHeader.ThisWeek, HistoryHeader.Month(11, null), HistoryHeader.Month(10, null)),
            sections.map { it.header },
        )
        assertEquals(listOf(3, 2, 4, 1), sections.flatMap { it.entries }.map { it.captureId.toLongs { _, low -> low.toInt() } })
    }

    @Test
    fun theWeekStartsOnMondayInCampusTime() {
        // Monday 00:30 on campus, still Sunday in UTC; then Sunday 23:30 on campus
        assertEquals(HistoryHeader.ThisWeek, headerAt("2026-11-22T17:30:00Z"))
        assertEquals(HistoryHeader.Month(11, null), headerAt("2026-11-22T16:30:00Z"))
    }

    @Test
    fun onMondayThereIsNoRestOfTheWeek() {
        val monday = Instant.parse("2026-11-23T03:00:00Z")

        assertEquals(
            HistoryHeader.Month(11, null),
            historySectionsOf(listOf(sampleEntry(1, "2026-11-22T03:00:00Z")), monday).single().header,
        )
    }

    @Test
    fun aMonthOfAnotherYearSaysItsYear() {
        assertEquals(HistoryHeader.Month(11, 2025), headerAt("2025-11-25T05:00:00Z"))
    }

    @Test
    fun aPhotoFromAClockAheadCountsAsToday() {
        assertEquals(HistoryHeader.Today, headerAt("2026-11-26T05:00:00Z"))
    }

    @Test
    fun catsAreCountedByPhotoMostFirst() {
        val history =
            listOf(
                sampleEntry(1, "2026-11-25T05:00:00Z", gary.id, abu.id),
                sampleEntry(2, "2026-11-25T05:10:00Z", gary.id, bubu.id),
            )

        val counted = photoCatsOf(history, listOf(bubu, gary, abu))

        assertEquals(listOf("Gary" to 2, "Abu" to 1, "Bubu" to 1), counted.map { it.cat.displayName to it.photos })
    }

    @Test
    fun catsOutsideYourCollectionOrPhotosAreLeftOut() {
        val history = listOf(sampleEntry(1, "2026-11-25T05:00:00Z", gary.id, abu.id))

        assertEquals(listOf(gary), photoCatsOf(history, listOf(gary, bubu)).map { it.cat })
    }

    private fun headerAt(takenAt: String) = historySectionsOf(listOf(sampleEntry(1, takenAt)), wednesday).single().header
}
