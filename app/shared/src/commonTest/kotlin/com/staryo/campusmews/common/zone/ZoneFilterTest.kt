package com.staryo.campusmews.common.zone

import com.staryo.campusmews.feature.cat.api.sampleCat
import com.staryo.campusmews.model.map.Zone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class ZoneFilterTest {
    private val oyen = sampleCat().copy(id = Uuid.random(), zoneNames = listOf("Labtek V", "Labtek VI"))
    private val belang = sampleCat().copy(id = Uuid.random(), zoneNames = listOf("Labtek V"))
    private val abu = sampleCat().copy(id = Uuid.random(), zoneNames = listOf("CC Barat"))
    private val cats = listOf(oyen, belang, abu)

    private fun zone(
        name: String,
        band: Int?,
    ) = Zone(Uuid.random(), name, emptyList(), band)

    @Test
    fun nothingTickedKeepsEveryCat() {
        assertEquals(cats, catsInZones(cats, emptySet()))
    }

    @Test
    fun aCatAroundAnyTickedZoneIsKept() {
        assertEquals(listOf(oyen, abu), catsInZones(cats, setOf("Labtek VI", "CC Barat")))
    }

    @Test
    fun groupsRunSouthToNorthWithNoBandLast() {
        val zones = listOf(zone("Labtek V", 3), zone("Loose", null), zone("CC Barat", 2), zone("Gerbang Selatan", 1))

        assertEquals(listOf(1, 2, 3, null), zoneGroupsOf(zones, cats).map { it.band })
    }

    @Test
    fun zonesWithMoreCatsComeFirstAndEmptyOnesStay() {
        val zones = listOf(zone("Lab Doping", 3), zone("Labtek VI", 3), zone("Labtek V", 3))

        assertEquals(
            listOf(ZoneRow("Labtek V", 2), ZoneRow("Labtek VI", 1), ZoneRow("Lab Doping", 0)),
            zoneGroupsOf(zones, cats).single().zones,
        )
    }

    @Test
    fun searchKeepsMatchingZonesIgnoringCase() {
        val zones = listOf(zone("Labtek V", 3), zone("CC Barat", 2), zone("CC Timur", 2))

        assertEquals(listOf("CC Barat", "CC Timur"), zoneGroupsOf(zones, cats, " cc ").flatMap { group -> group.zones.map { it.name } })
    }

    @Test
    fun countsFollowTheCatsGiven() {
        val zones = listOf(zone("Labtek V", 3))

        assertEquals(
            1,
            zoneGroupsOf(zones, listOf(belang))
                .single()
                .zones
                .single()
                .cats,
        )
    }
}
