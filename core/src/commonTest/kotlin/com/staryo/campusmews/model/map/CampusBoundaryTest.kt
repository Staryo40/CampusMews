package com.staryo.campusmews.model.map

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.rule.geo.isPointInsidePolygon
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CampusBoundaryTest {
    private val shape = CampusBoundary.Default.shape

    @Test
    fun campusPointsAreInside() {
        assertTrue(isPointInsidePolygon(GeoLocation(-6.8905, 107.6105), shape))
        assertTrue(isPointInsidePolygon(GeoLocation(-6.8890, 107.6100), shape))
        assertTrue(isPointInsidePolygon(GeoLocation(-6.8925, 107.6125), shape))
    }

    @Test
    fun pointsAroundCampusAreOutside() {
        assertFalse(isPointInsidePolygon(GeoLocation(-6.8860, 107.6100), shape))
        assertFalse(isPointInsidePolygon(GeoLocation(-6.8900, 107.6145), shape))
        assertFalse(isPointInsidePolygon(GeoLocation(-6.9147, 107.6020), shape))
    }
}
