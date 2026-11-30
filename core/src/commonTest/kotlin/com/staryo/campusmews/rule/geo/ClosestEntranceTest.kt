package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusEntrances
import kotlin.test.Test
import kotlin.test.assertEquals

class ClosestEntranceTest {
    @Test
    fun pointNorthOfCampusIsClosestToGerbangUtara() {
        val north = GeoLocation(-6.8860, 107.6103)
        assertEquals("Gerbang Utara", closestEntrance(north, CampusEntrances.Default).name)
    }

    @Test
    fun pointSouthWestIsClosestToGerbangParkirSipil() {
        val southWest = GeoLocation(-6.8950, 107.6085)
        assertEquals("Gerbang Parkir Sipil", closestEntrance(southWest, CampusEntrances.Default).name)
    }
}
