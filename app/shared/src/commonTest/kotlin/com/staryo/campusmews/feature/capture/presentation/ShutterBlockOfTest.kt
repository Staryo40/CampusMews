package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.rule.geo.OutsideTier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ShutterBlockOfTest {
    @Test
    fun locationOffBlocksTheShutter() {
        assertEquals(ShutterBlock.NoLocation, shutterBlockOf(LocationFix.Off, CampusBoundary.Default))
    }

    @Test
    fun findingTheLocationBlocksTheShutter() {
        assertEquals(ShutterBlock.FindingLocation, shutterBlockOf(LocationFix.Finding, CampusBoundary.Default))
    }

    @Test
    fun aFuzzyFixBlocksTheShutterBeforeTheCampusEdge() {
        assertEquals(ShutterBlock.FuzzyLocation, shutterBlockOf(LocationFix.Fuzzy(GeoLocation(-6.8860, 107.6103)), CampusBoundary.Default))
    }

    @Test
    fun locationOutsideCampusBlocksTheShutterWithItsTier() {
        val outside = GeoLocation(-6.8860, 107.6103)
        val block = assertIs<ShutterBlock.OutsideCampus>(shutterBlockOf(LocationFix.At(outside), CampusBoundary.Default))
        assertEquals(outside, block.you)
        assertIs<OutsideTier.Near>(block.tier)
    }

    @Test
    fun locationInsideCampusAllowsTheShutter() {
        assertNull(shutterBlockOf(LocationFix.At(GeoLocation(-6.8905, 107.6105)), CampusBoundary.Default))
    }
}
