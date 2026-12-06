package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.Box
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CatsLeavingJournalTest {
    private val gary = Uuid.random()
    private val abu = Uuid.random()

    private fun entry(vararg cats: Uuid) =
        CaptureHistoryEntry(
            captureId = Uuid.random(),
            takenAt = Instant.parse("2026-11-02T04:00:00Z"),
            thumbnailUrl = "http://server.test/images/captures/a.jpg",
            catCount = cats.size,
            mainCatName = "Gary",
            locationName = "Labtek V",
            catIds = cats.toList(),
            mainTier = RevealTier.MATCHED,
            mainBox = Box(10, 20, 300, 400),
            firstGuess = null,
        )

    @Test
    fun catOnlyInThisPhotoLeaves() {
        val photo = entry(gary, abu)

        assertEquals(listOf(abu), catsLeavingJournal(photo.captureId, listOf(photo, entry(gary))))
    }

    @Test
    fun catsInOtherPhotosStay() {
        val photo = entry(gary)

        assertEquals(emptyList(), catsLeavingJournal(photo.captureId, listOf(photo, entry(gary), entry(abu))))
    }

    @Test
    fun photoNotInHistoryTakesNothing() {
        assertEquals(emptyList(), catsLeavingJournal(Uuid.random(), listOf(entry(gary))))
    }
}
