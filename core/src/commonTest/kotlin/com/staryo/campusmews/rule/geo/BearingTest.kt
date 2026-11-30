package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.test.Test
import kotlin.test.assertEquals

class BearingTest {
    private val origin = GeoLocation(-6.89, 107.61)

    @Test
    fun northIsZero() {
        assertEquals(0.0, bearingDegrees(origin, GeoLocation(-6.88, 107.61)), 0.01)
    }

    @Test
    fun eastIsNinety() {
        assertEquals(90.0, bearingDegrees(origin, GeoLocation(-6.89, 107.62)), 0.01)
    }

    @Test
    fun southIsOneEighty() {
        assertEquals(180.0, bearingDegrees(origin, GeoLocation(-6.90, 107.61)), 0.01)
    }

    @Test
    fun westIsTwoSeventy() {
        assertEquals(270.0, bearingDegrees(origin, GeoLocation(-6.89, 107.60)), 0.01)
    }
}
