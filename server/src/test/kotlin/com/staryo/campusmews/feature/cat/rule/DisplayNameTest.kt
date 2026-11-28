package com.staryo.campusmews.feature.cat.rule

import kotlin.test.Test
import kotlin.test.assertEquals

class DisplayNameTest {
    @Test
    fun givenNameWins() {
        assertEquals("Siti", displayName("Siti", 12, "Labtek V"))
    }

    @Test
    fun unnamedCatGetsNumberAndZone() {
        assertEquals("Cat 12 · Labtek V", displayName(null, 12, "Labtek V"))
    }
}
