package com.staryo.campusmews.feature.capture.rule.reveal

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.capture.RevealTier
import kotlin.test.Test
import kotlin.test.assertEquals

class RevealTierOfTest {
    @Test
    fun matchedAndConfirmedShowAsItIs() {
        assertEquals(RevealTier.MATCHED, revealTierOf(DetectionIdentityState.MATCHED))
        assertEquals(RevealTier.MATCHED, revealTierOf(DetectionIdentityState.CONFIRMED))
    }

    @Test
    fun suspectedShowsAsLooksLike() {
        assertEquals(RevealTier.SUSPECTED, revealTierOf(DetectionIdentityState.SUSPECTED))
    }

    @Test
    fun wildShowsAsNewCat() {
        assertEquals(RevealTier.NEW, revealTierOf(DetectionIdentityState.WILD))
    }
}
