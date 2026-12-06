package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.feature.cat.api.sampleCat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class MapUiStateTest {
    private val met = sampleCat(caughtByMe = true)
    private val notMet =
        sampleCat(caughtByMe = false).copy(
            id = Uuid.parse("9b2e4c1a-7d3f-4e8a-b6c5-1f0a2d3e4b5c"),
            displayName = "Belang",
            zoneNames = listOf("CC Barat"),
        )
    private val signedIn = MapUiState(signedIn = true, cats = listOf(met, notMet))

    @Test
    fun allCatsKeepsEveryCat() {
        assertEquals(listOf(met, notMet), signedIn.pins)
    }

    @Test
    fun mineKeepsOnlyMetCats() {
        assertEquals(listOf(met), signedIn.copy(mode = MapMode.Mine).pins)
    }

    @Test
    fun notMetOnlyKeepsCatsYouHaventMet() {
        assertEquals(listOf(notMet), signedIn.copy(onlyNotMet = true).pins)
    }

    @Test
    fun notMetOnlyDoesNothingInMine() {
        val state = signedIn.copy(mode = MapMode.Mine, onlyNotMet = true)

        assertEquals(listOf(met), state.pins)
        assertFalse(state.filtered)
    }

    @Test
    fun guestsSeeEveryCatWhateverTheMode() {
        val guestCat = sampleCat(caughtByMe = null)
        val state = MapUiState(signedIn = false, cats = listOf(guestCat), mode = MapMode.Mine, onlyNotMet = true)

        assertEquals(listOf(guestCat), state.pins)
    }

    @Test
    fun tickedZonesKeepCatsUsuallyAroundAnyOfThem() {
        assertEquals(listOf(notMet), signedIn.copy(ticked = setOf("CC Barat")).pins)
        assertEquals(listOf(met, notMet), signedIn.copy(ticked = setOf("CC Barat", "Labtek V")).pins)
    }

    @Test
    fun filtersThatLeaveNoPinAreANoMatch() {
        val state = signedIn.copy(onlyNotMet = true, ticked = setOf("Labtek V"))

        assertTrue(state.filtered)
        assertTrue(state.noMatch)
    }

    @Test
    fun nothingLoadedYetIsNotANoMatch() {
        assertFalse(MapUiState(signedIn = true, ticked = setOf("Labtek V")).noMatch)
    }

    @Test
    fun aZoneCardListsEveryCatAroundIt() {
        val state = signedIn.copy(mode = MapMode.Mine)

        assertEquals(listOf(notMet), state.catsAround("CC Barat"))
    }
}
