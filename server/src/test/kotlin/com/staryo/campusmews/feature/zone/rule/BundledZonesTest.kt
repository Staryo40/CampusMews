package com.staryo.campusmews.feature.zone.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BundledZonesTest {
    private val zones = zonesFromGeoJson(javaClass.classLoader.getResource("zones.geojson")!!.readText())

    @Test
    fun bundledFileHoldsTheCampusZones() {
        assertEquals(84, zones.size)
        assertEquals(zones.size, zones.map { it.name }.toSet().size)
    }

    @Test
    fun everyZoneSitsInOneOfTheFiveBands() {
        assertTrue(zones.all { it.band in 1..5 })
    }
}
