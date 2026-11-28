package com.staryo.campusmews.feature.cat.rule

import com.staryo.campusmews.feature.common.rule.haversineM
import com.staryo.campusmews.model.common.GeoLocation
import kotlin.test.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MedoidTest {
    private val home = GeoLocation(-6.8904, 107.6090)
    private val homeSightings = (0 until 4).map { GeoLocation(home.lat + it * 0.00005, home.lon + it * 0.00005) }
    private val farAway = GeoLocation(home.lat, home.lon + 300 / 110_000.0)

    @Test
    fun oneFarDayDoesNotDragThePin() {
        val pin = medoid(homeSightings + farAway)!!
        assertTrue(haversineM(pin, home) < 30, "pin ${haversineM(pin, home)} m from home")
    }

    @Test
    fun pinIsAlwaysARealSighting() {
        val points = homeSightings + farAway
        assertTrue(medoid(points) in points)
    }

    @Test
    fun noSightingsMeansNoPin() {
        assertNull(medoid(emptyList()))
    }
}
