package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.model.player.ZoneCount
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class WalkedZonesTest {
    private fun zone(
        name: String,
        band: Int?,
    ) = Zone(Uuid.random(), name, emptyList(), band)

    @Test
    fun bandsGoNorthToSouthAndTheUnbandedLast() {
        val zones = listOf(zone("Gerbang", null), zone("CC Barat", 2), zone("CAS", 5), zone("Labtek V", 3))
        val walked = listOf("Gerbang", "CC Barat", "CAS", "Labtek V").map { ZoneCount(it, 1) }

        assertEquals(listOf(5, 3, 2, null), walkedBandsOf(walked, zones).map { it.band })
    }

    @Test
    fun mostPhotosComeFirstThenTheName() {
        val zones = listOf("CAS", "Perpustakaan", "Albar").map { zone(it, 5) }
        val walked = listOf(ZoneCount("CAS", 1), ZoneCount("Perpustakaan", 3), ZoneCount("Albar", 1))

        assertEquals(listOf("Perpustakaan", "Albar", "CAS"), walkedBandsOf(walked, zones).single().zones.map { it.name })
    }

    @Test
    fun withoutTheMapsZonesTheyAreAllOneGroup() {
        val walked = listOf(ZoneCount("CAS", 1), ZoneCount("Labtek V", 3))

        assertEquals(listOf(null), walkedBandsOf(walked, emptyList()).map { it.band })
    }
}
