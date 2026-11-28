package com.staryo.campusmews.feature.collection.rule

import com.staryo.campusmews.enums.DetectionIdentityState.CONFIRMED
import com.staryo.campusmews.enums.DetectionIdentityState.MATCHED
import com.staryo.campusmews.enums.DetectionIdentityState.SUSPECTED
import com.staryo.campusmews.enums.DetectionIdentityState.WILD
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class IsCollectedTest {
    @Test
    fun matchedSuspectedAndConfirmedAreCollectedEvenWhenNotRevealed() {
        for (state in listOf(MATCHED, SUSPECTED, CONFIRMED)) {
            assertTrue(isCollected(state, isRevealed = false), "$state")
            assertTrue(isCollected(state, isRevealed = true), "$state")
        }
    }

    @Test
    fun revealedWildIsCollected() {
        assertTrue(isCollected(WILD, isRevealed = true))
    }

    @Test
    fun hiddenWildIsNotCollected() {
        assertFalse(isCollected(WILD, isRevealed = false))
    }
}
