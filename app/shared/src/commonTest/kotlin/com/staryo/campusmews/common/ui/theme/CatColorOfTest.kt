package com.staryo.campusmews.common.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class CatColorOfTest {
    private val tints = CampusColors().catTints

    @Test
    fun aCatAlwaysGetsTheSameColour() {
        val id = Uuid.random()
        
        assertEquals(catColorOf(id, tints), catColorOf(Uuid.parse(id.toString()), tints))
    }

    @Test
    fun catsSpreadOverEveryTint() {
        val colours = (0L..7L).map { catColorOf(Uuid.fromLongs(42L, it), tints) }.toSet()
        
        assertEquals(tints.toSet(), colours)
    }

    @Test
    fun negativeBitsStillPickATint() {
        assertEquals(tints[3], catColorOf(Uuid.fromLongs(0L, -1L), tints))
    }
}
