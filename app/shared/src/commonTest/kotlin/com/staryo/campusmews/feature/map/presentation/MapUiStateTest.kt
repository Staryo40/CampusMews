package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.feature.cat.api.sampleCat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class MapUiStateTest {
    private val caught = sampleCat(caughtByMe = true)
    private val notCaught = sampleCat(caughtByMe = false).copy(
        id = Uuid.parse("9b2e4c1a-7d3f-4e8a-b6c5-1f0a2d3e4b5c"),
        displayName = "Belang",
        zoneNames = listOf("CC Barat"),
    )
    private val signedIn = MapUiState(signedIn = true, cats = listOf(caught, notCaught))

    @Test
    fun allFilterKeepsEveryCat() {
        assertEquals(listOf(caught, notCaught), signedIn.pins)
    }

    @Test
    fun mineFilterKeepsOnlyCaughtCats() {
        assertEquals(listOf(caught), signedIn.copy(filter = CatFilter.Mine).pins)
    }

    @Test
    fun notCaughtFilterKeepsOnlyUncaughtCats() {
        assertEquals(listOf(notCaught), signedIn.copy(filter = CatFilter.NotCaught).pins)
    }

    @Test
    fun catchFilterIsIgnoredForGuest() {
        val guestCat = sampleCat(caughtByMe = null)
        val state = MapUiState(signedIn = false, cats = listOf(guestCat), filter = CatFilter.Mine)

        assertEquals(listOf(guestCat), state.pins)
    }

    @Test
    fun zoneFilterKeepsCatsInAnyCheckedZone() {
        assertEquals(listOf(notCaught), signedIn.copy(zoneFilter = setOf("CC Barat")).pins)
        assertEquals(listOf(caught, notCaught), signedIn.copy(zoneFilter = setOf("CC Barat", "Labtek V")).pins)
    }

    @Test
    fun catchAndZoneFiltersCombine() {
        val state = signedIn.copy(filter = CatFilter.Mine, zoneFilter = setOf("CC Barat"))

        assertEquals(emptyList(), state.pins)
    }
}
