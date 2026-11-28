package com.staryo.campusmews.feature.cat.rule

import com.staryo.campusmews.feature.cat.CatFixtures.id
import com.staryo.campusmews.feature.cat.CatFixtures.sighting
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CoverRuleTest {
    private val sightings = listOf(sighting(1, takenAt = 100), sighting(2, takenAt = 200), sighting(3, takenAt = 300))

    @Test
    fun chosenCoverWinsWhileItIsAPublicSighting() {
        assertEquals(id(3), chooseCover(id(3), sightings, emptyMap()))
    }

    @Test
    fun chosenCoverIsIgnoredOnceItIsNotThisCatsPhoto() {
        assertEquals(id(1), chooseCover(id(99), sightings, emptyMap()))
    }

    @Test
    fun photoWithFewestDetectionsWins() {
        val counts = mapOf(id(1) to 3, id(2) to 1, id(3) to 2)
        assertEquals(id(2), chooseCover(null, sightings, counts))
    }

    @Test
    fun tieGoesToEarliestPhoto() {
        val counts = mapOf(id(1) to 2, id(2) to 1, id(3) to 1)
        assertEquals(id(2), chooseCover(null, sightings, counts))
    }

    @Test
    fun noSightingsMeansNoCover() {
        assertNull(chooseCover(null, emptyList(), emptyMap()))
    }
}
