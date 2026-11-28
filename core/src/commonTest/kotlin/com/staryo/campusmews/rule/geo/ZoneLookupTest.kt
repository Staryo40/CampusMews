package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.rule.geo.TestZones.all
import com.staryo.campusmews.rule.geo.TestZones.labtekV
import com.staryo.campusmews.rule.geo.TestZones.scienceArea
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ZoneLookupTest {
    @Test
    fun pointInNoZoneReturnsEmpty() {
        assertTrue(pointZones(GeoLocation(20.0, 20.0), all).isEmpty())
    }

    @Test
    fun pointInOneZoneReturnsIt() {
        assertEquals(listOf(scienceArea), pointZones(GeoLocation(3.0, 3.0), all))
    }

    @Test
    fun pointInOverlappingZonesReturnsBoth() {
        assertEquals(setOf(scienceArea, labtekV), pointZones(GeoLocation(1.5, 1.5), all).toSet())
    }

    @Test
    fun smallestOverlappingZoneWins() {
        assertEquals("Labtek V", captureLocationName(GeoLocation(1.5, 1.5), all))
    }

    @Test
    fun pointOutsideAllZonesIsItbCampus() {
        assertEquals("ITB Campus", captureLocationName(GeoLocation(20.0, 20.0), all))
    }
}
