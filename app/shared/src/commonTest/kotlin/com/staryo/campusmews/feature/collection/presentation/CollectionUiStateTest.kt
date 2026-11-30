package com.staryo.campusmews.feature.collection.presentation

import com.staryo.campusmews.feature.cat.api.sampleCat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CollectionUiStateTest {
    private val met = sampleCat(caughtByMe = true).copy(id = Uuid.random(), zoneNames = listOf("Labtek V"))
    private val notMet = sampleCat(caughtByMe = false).copy(id = Uuid.random(), zoneNames = listOf("CC Barat"))
    private val guestCat = sampleCat().copy(id = Uuid.random())

    @Test
    fun mineKeepsOnlyCatsYouveMet() {
        val state = CollectionUiState(signedIn = true, cats = listOf(met, notMet))

        assertEquals(listOf(met), state.shown)
    }

    @Test
    fun allCatsKeepsEveryCat() {
        val state = CollectionUiState(signedIn = true, cats = listOf(met, notMet), mode = CollectionMode.All)

        assertEquals(listOf(met, notMet), state.shown)
    }

    @Test
    fun onlyNotMetKeepsTheCatsYouHaventMet() {
        val state = CollectionUiState(signedIn = true, cats = listOf(met, notMet), mode = CollectionMode.All, onlyNotMet = true)

        assertEquals(listOf(notMet), state.shown)
    }

    @Test
    fun onlyNotMetIsIgnoredForAGuest() {
        val state = CollectionUiState(signedIn = false, cats = listOf(guestCat), mode = CollectionMode.All, onlyNotMet = true)

        assertEquals(listOf(guestCat), state.shown)
    }

    @Test
    fun tickedZonesNarrowTheShownCats() {
        val state = CollectionUiState(signedIn = true, cats = listOf(met, notMet), mode = CollectionMode.All, ticked = setOf("CC Barat"))

        assertEquals(listOf(notMet), state.shown)
        assertEquals(listOf(notMet), state.inZones)
    }

    @Test
    fun zonesCountTheModesCatsBeforeZones() {
        val state = CollectionUiState(signedIn = true, cats = listOf(met, notMet), ticked = setOf("CC Barat"))

        assertEquals(listOf(met), state.inMode)
    }

    @Test
    fun catsNotSeenForAMonthMoveToTheEnd() {
        val now = Instant.parse("2026-11-30T00:00:00Z")
        val old = met.copy(id = Uuid.random(), lastSeenAt = now - 40.days)
        val recent = met.copy(id = Uuid.random(), lastSeenAt = now - 2.days)
        val alsoRecent = met.copy(id = Uuid.random(), lastSeenAt = now - 29.days)

        assertEquals(listOf(recent, alsoRecent, old), staleLast(listOf(old, recent, alsoRecent), now))
    }
}
