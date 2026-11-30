package com.staryo.campusmews.feature.capture.ui.component

import com.staryo.campusmews.feature.capture.mainReveal
import com.staryo.campusmews.feature.capture.newReveal
import com.staryo.campusmews.feature.capture.suspectedReveal
import kotlin.test.Test
import kotlin.test.assertEquals

class RevealLinesTest {
    @Test
    fun matchedCatIsNamedForSure() {
        assertEquals("it's Oyen!", revealLineOf(mainReveal))
    }

    @Test
    fun suspectedCatIsAQuestion() {
        assertEquals("looks like Belang?", revealLineOf(suspectedReveal))
    }

    @Test
    fun newCatIsNotNamed() {
        assertEquals("new cat!", revealLineOf(newReveal))
    }
}
