package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.CampusEntrances
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class OutsideTierTest {
    private fun tierOf(point: GeoLocation) = outsideTierOf(point, CampusBoundary.Default, CampusEntrances.Default)

    @Test
    fun underFiveHundredMetresFromAnEntranceIsNear() {
        val tier = assertIs<OutsideTier.Near>(tierOf(GeoLocation(-6.8860, 107.6103)))
        assertEquals("Gerbang Utara", tier.entrance.name)
        assertTrue(tier.distanceM in 150.0..250.0, "distance ${tier.distanceM}")
    }

    @Test
    fun inTownIsFarWithBearingTowardThePoint() {
        // Bandung's Alun-alun, south-west of the campus
        val tier = assertIs<OutsideTier.Far>(tierOf(GeoLocation(-6.9218, 107.6071)))
        assertTrue(tier.bearingDegrees in 180.0..200.0, "bearing ${tier.bearingDegrees}")
    }

    @Test
    fun overTwentyKilometresIsAway() {
        // Jakarta
        assertEquals(OutsideTier.Away, tierOf(GeoLocation(-6.2088, 106.8456)))
    }
}
