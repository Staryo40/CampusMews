package com.staryo.campusmews.rule.map

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class ZoneColoursTest {
    @Test
    fun zonesSharingAnEdgeAreNeighbours() {
        assertTrue(areNeighbours(square(0.0, 0.0, 10.0), square(10.0, 0.0, 10.0)))
    }

    @Test
    fun zonesTouchingAtACornerAreNeighbours() {
        assertTrue(areNeighbours(square(0.0, 0.0, 10.0), square(10.0, 10.0, 10.0)))
    }

    @Test
    fun zonesWithinTheToleranceAreNeighbours() {
        assertTrue(areNeighbours(square(0.0, 0.0, 10.0), square(11.0, 0.0, 10.0)))
    }

    @Test
    fun zonesSlightlyOverlappingAreNeighbours() {
        assertTrue(areNeighbours(square(0.0, 0.0, 10.0), square(7.0, 3.0, 10.0)))
    }

    @Test
    fun aZoneInsideAnotherIsItsNeighbour() {
        assertTrue(areNeighbours(square(0.0, 0.0, 30.0), square(10.0, 10.0, 5.0)))
    }

    @Test
    fun zonesAFewMetresApartAreNotNeighbours() {
        assertFalse(areNeighbours(square(0.0, 0.0, 10.0), square(15.0, 0.0, 10.0)))
    }

    @Test
    fun aGridOfTouchingZonesNeverRepeatsAColourNextToItself() {
        val zones = (0 until 25).map { zone(it, square((it % 5) * 10.0, (it / 5) * 10.0, 10.0)) }

        val colours = zoneColours(zones, colours = 5)

        for (a in zones) {
            for (b in zones) {
                if (a !== b && areNeighbours(a.shape, b.shape)) assertNotEquals(colours[a.id], colours[b.id], "${a.name} / ${b.name}")
            }
        }
        assertTrue(colours.values.toSet().size <= 4)
    }

    @Test
    fun farApartZonesShareTheFirstColour() {
        val zones = listOf(zone(0, square(0.0, 0.0, 10.0)), zone(1, square(100.0, 0.0, 10.0)))

        assertEquals(setOf(0), zoneColours(zones, colours = 5).values.toSet())
    }

    @Test
    fun moreNeighboursThanColoursStillStayInThePalette() {
        val zones = (0 until 4).map { zone(it, square(it * 2.0, 0.0, 10.0)) }

        val colours = zoneColours(zones, colours = 3)

        assertEquals(zones.map { it.id }.toSet(), colours.keys)
        assertTrue(colours.values.all { it in 0 until 3 })
    }

    private fun zone(
        n: Int,
        shape: List<GeoLocation>,
    ) = Zone(Uuid.fromLongs(0, n.toLong()), "zone $n", shape, null)

    // a square of the given side in metres, its south-west corner x/y metres from a campus point
    private fun square(
        x: Double,
        y: Double,
        side: Double,
    ): List<GeoLocation> =
        listOf(x to y, x + side to y, x + side to y + side, x to y + side).map { (east, north) ->
            GeoLocation(LAT + north / METRES, LON + east / (METRES * cos(LAT * PI / 180)))
        }

    private companion object {
        const val LAT = -6.8915
        const val LON = 107.6107
        const val METRES = 111_320.0
    }
}
