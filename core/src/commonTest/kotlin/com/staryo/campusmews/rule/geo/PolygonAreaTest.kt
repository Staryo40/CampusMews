package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.test.Test
import kotlin.test.assertEquals

class PolygonAreaTest {
    private val unitSquare = TestZones.square(0.0, 0.0, 1.0, 1.0)

    @Test
    fun unitSquareHasAreaOne() {
        assertEquals(1.0, polygonArea(unitSquare), 1e-9)
    }

    @Test
    fun reversedPointOrderGivesSameArea() {
        assertEquals(polygonArea(unitSquare), polygonArea(unitSquare.reversed()), 1e-9)
    }

    @Test
    fun lShapeHasAreaThree() {
        val lShape =
            listOf(
                GeoLocation(0.0, 0.0),
                GeoLocation(0.0, 2.0),
                GeoLocation(1.0, 2.0),
                GeoLocation(1.0, 1.0),
                GeoLocation(2.0, 1.0),
                GeoLocation(2.0, 0.0),
            )
        assertEquals(3.0, polygonArea(lShape), 1e-9)
    }
}
