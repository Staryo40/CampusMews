package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.rule.geo.TestZones.all
import com.staryo.campusmews.rule.geo.TestZones.sighting
import com.staryo.campusmews.rule.geo.TestZones.t1
import com.staryo.campusmews.rule.geo.TestZones.t2
import com.staryo.campusmews.rule.geo.TestZones.t3
import com.staryo.campusmews.rule.geo.TestZones.t4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CatZoneRankingTest {
    @Test
    fun mostSeenZoneWins() {
        val sightings =
            listOf(
                sighting(10.5, 10.5, t1),
                sighting(10.5, 10.5, t2),
                sighting(3.0, 3.0, t3),
            )
        assertEquals("CC Barat", catPlaceholderZone(sightings, all))
    }

    @Test
    fun sightingInOverlapCountsForBothZones() {
        val sightings =
            listOf(
                sighting(1.5, 1.5, t1),
                sighting(1.5, 1.5, t2),
                sighting(3.0, 3.0, t3),
            )
        assertEquals("Science area", catPlaceholderZone(sightings, all))
    }

    @Test
    fun tieGoesToZoneWithEarlierSighting() {
        assertEquals("Science area", catPlaceholderZone(listOf(sighting(10.5, 10.5, t2), sighting(3.0, 3.0, t1)), all))
        assertEquals("CC Barat", catPlaceholderZone(listOf(sighting(10.5, 10.5, t1), sighting(3.0, 3.0, t2)), all))
    }

    @Test
    fun noSightingInAnyZoneIsItbCampus() {
        assertEquals("ITB Campus", catPlaceholderZone(listOf(sighting(20.0, 20.0, t1)), all))
    }

    @Test
    fun noSightingsAtAllIsItbCampus() {
        assertEquals("ITB Campus", catPlaceholderZone(emptyList(), all))
    }

    @Test
    fun tagsAreOrderedBySightingCount() {
        val sightings =
            listOf(
                sighting(1.5, 1.5, t1),
                sighting(1.5, 1.5, t2),
                sighting(3.0, 3.0, t3),
                sighting(10.5, 10.5, t4),
            )
        assertEquals(listOf("Science area", "Labtek V", "CC Barat"), catLocationTags(sightings, all))
    }

    @Test
    fun eachZoneAppearsOnce() {
        val sightings =
            listOf(
                sighting(10.5, 10.5, t1),
                sighting(10.5, 10.5, t2),
                sighting(10.5, 10.5, t3),
            )
        assertEquals(listOf("CC Barat"), catLocationTags(sightings, all))
    }

    @Test
    fun noMatchingZoneGivesNoTags() {
        assertTrue(catLocationTags(listOf(sighting(20.0, 20.0, t1)), all).isEmpty())
    }
}
