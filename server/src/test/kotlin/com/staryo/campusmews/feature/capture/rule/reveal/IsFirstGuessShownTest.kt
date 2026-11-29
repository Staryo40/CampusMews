package com.staryo.campusmews.feature.capture.rule.reveal

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class IsFirstGuessShownTest {
    private val abu = Uuid.random()
    private val bubu = Uuid.random()

    @Test
    fun sameCatHidesIt() {
        assertFalse(isFirstGuessShown(abu, "Abu", abu))
    }

    @Test
    fun movedToAnotherCatShowsIt() {
        assertTrue(isFirstGuessShown(abu, "Abu", bubu))
    }

    @Test
    fun mergedAwayWithFrozenNameShowsIt() {
        assertTrue(isFirstGuessShown(null, "Abu", bubu))
    }

    @Test
    fun mergedAwayWithoutNameHidesIt() {
        assertFalse(isFirstGuessShown(null, null, bubu))
    }
}
