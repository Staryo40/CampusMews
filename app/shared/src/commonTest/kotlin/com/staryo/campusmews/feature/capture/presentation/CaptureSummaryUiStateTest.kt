package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.feature.capture.mainReveal
import com.staryo.campusmews.feature.capture.newReveal
import com.staryo.campusmews.feature.capture.sampleSummary
import com.staryo.campusmews.feature.capture.suspectedReveal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CaptureSummaryUiStateTest {
    @Test
    fun serverMainIsShownByDefault() {
        val state = CaptureSummaryUiState(summary = sampleSummary())

        assertEquals(mainReveal, state.main)
        assertEquals(listOf(suspectedReveal, newReveal), state.others)
    }

    @Test
    fun choosingAnotherCatSwapsItWithTheServerMain() {
        val state = CaptureSummaryUiState(summary = sampleSummary(), mainCatId = newReveal.cat.id)

        assertEquals(newReveal, state.main)
        assertEquals(listOf(mainReveal, suspectedReveal), state.others)
    }

    @Test
    fun nothingLoadedHasNoCats() {
        val state = CaptureSummaryUiState()

        assertNull(state.main)
        assertTrue(state.others.isEmpty())
    }
}
