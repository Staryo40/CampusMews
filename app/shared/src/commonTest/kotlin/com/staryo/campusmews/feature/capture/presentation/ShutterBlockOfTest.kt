package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ShutterBlockOfTest {
    @Test
    fun noLocationBlocksTheShutter() {
        assertEquals(ShutterBlock.NoLocation, shutterBlockOf(null, CampusBoundary.Default))
    }

    @Test
    fun locationOutsideCampusBlocksTheShutter() {
        assertEquals(ShutterBlock.OutsideCampus, shutterBlockOf(GeoLocation(-6.80, 107.60), CampusBoundary.Default))
    }

    @Test
    fun locationInsideCampusAllowsTheShutter() {
        assertNull(shutterBlockOf(GeoLocation(-6.8905, 107.6105), CampusBoundary.Default))
    }
}
