package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PointInPolygonTest {
    private val square =
        listOf(
            GeoLocation(0.0, 0.0),
            GeoLocation(0.0, 1.0),
            GeoLocation(1.0, 1.0),
            GeoLocation(1.0, 0.0),
        )

    private val lShape =
        listOf(
            GeoLocation(0.0, 0.0),
            GeoLocation(0.0, 2.0),
            GeoLocation(1.0, 2.0),
            GeoLocation(1.0, 1.0),
            GeoLocation(2.0, 1.0),
            GeoLocation(2.0, 0.0),
        )

    // SQUARE
    @Test
    fun pointInsideSquareIsInside() {
        assertTrue(isPointInsidePolygon(GeoLocation(0.5, 0.5), square))
    }

    @Test
    fun pointOutsideSquareIsOutside() {
        assertFalse(isPointInsidePolygon(GeoLocation(1.5, 0.5), square))
        assertFalse(isPointInsidePolygon(GeoLocation(0.5, -0.5), square))
    }

    @Test
    fun pointOnLeftEdgeIsInside() {
        assertTrue(isPointInsidePolygon(GeoLocation(0.5, 0.0), square))
    }

    @Test
    fun pointOnRightEdgeIsInside() {
        assertTrue(isPointInsidePolygon(GeoLocation(0.5, 1.0), square))
    }

    @Test
    fun pointOnBottomEdgeIsInside() {
        assertTrue(isPointInsidePolygon(GeoLocation(0.0, 0.5), square))
    }

    @Test
    fun pointOnTopEdgeIsInside() {
        assertTrue(isPointInsidePolygon(GeoLocation(1.0, 0.5), square))
    }

    @Test
    fun pointOnCornerIsInside() {
        assertTrue(isPointInsidePolygon(GeoLocation(1.0, 1.0), square))
        assertTrue(isPointInsidePolygon(GeoLocation(0.0, 0.0), square))
    }

    // L-SHAPE
    @Test
    fun pointInNotchOfConcavePolygonIsOutside() {
        assertFalse(isPointInsidePolygon(GeoLocation(1.5, 1.5), lShape))
    }

    @Test
    fun pointInArmOfConcavePolygonIsInside() {
        assertTrue(isPointInsidePolygon(GeoLocation(1.5, 0.5), lShape))
        assertTrue(isPointInsidePolygon(GeoLocation(0.5, 1.5), lShape))
    }

    // OTHER
    @Test
    fun polygonWithFewerThanThreePointsContainsNothing() {
        val point = GeoLocation(0.5, 0.5)
        assertFalse(isPointInsidePolygon(point, emptyList()))
        assertFalse(isPointInsidePolygon(point, listOf(GeoLocation(0.0, 0.0))))
        assertFalse(isPointInsidePolygon(point, listOf(GeoLocation(0.0, 0.0), GeoLocation(0.0, 1.0))))
    }
}
