package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class CaptureZoneTest {
    private fun square(
        name: String,
        from: Double,
        to: Double,
    ) = Zone(
        Uuid.random(),
        name,
        listOf(GeoLocation(from, from), GeoLocation(from, to), GeoLocation(to, to), GeoLocation(to, from)),
        null,
    )

    @Test
    fun smallestZoneHoldingThePointWins() {
        val zones = listOf(square("Campus", 0.0, 10.0), square("Labtek V", 1.0, 2.0))

        assertEquals("Labtek V", captureZone(GeoLocation(1.5, 1.5), zones)!!.name)
    }

    @Test
    fun pointOutsideEveryZoneHasNone() {
        assertNull(captureZone(GeoLocation(20.0, 20.0), listOf(square("Labtek V", 1.0, 2.0))))
    }
}
