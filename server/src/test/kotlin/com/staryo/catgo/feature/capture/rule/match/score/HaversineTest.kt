package com.staryo.catgo.feature.capture.rule.match.score

import com.staryo.catgo.model.common.GeoLocation
import kotlin.test.Test
import kotlin.test.assertEquals

class HaversineTest {
    private val itb = GeoLocation(-6.8915, 107.6107)

    @Test
    fun samePointIsZero() {
        assertEquals(0.0, haversineM(itb, itb), 1e-9)
    }

    @Test
    fun thousandthOfDegreeLatitudeIsAbout111Metres() {
        assertEquals(111.2, haversineM(itb, GeoLocation(itb.lat + 0.001, itb.lon)), 0.5)
    }

    @Test
    fun distanceIsSymmetric() {
        val other = GeoLocation(-6.8890, 107.6130)
        assertEquals(haversineM(itb, other), haversineM(other, itb), 1e-9)
    }
}
