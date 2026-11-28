package com.staryo.campusmews.feature.collection.presentation

import com.staryo.campusmews.feature.cat.api.sampleCat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class CollectionUiStateTest {
    private val caught = sampleCat(caughtByMe = true)
    private val notCaught = sampleCat(caughtByMe = false).copy(id = Uuid.parse("9b2e4c1a-7d3f-4e8a-b6c5-1f0a2d3e4b5c"), displayName = "Belang")

    @Test
    fun personalKeepsOnlyCaughtCats() {
        val state = CollectionUiState(signedIn = true, cats = listOf(caught, notCaught))

        assertEquals(listOf(caught), state.personal)
    }

    @Test
    fun allFilterKeepsEveryCat() {
        val state = CollectionUiState(signedIn = true, cats = listOf(caught, notCaught))

        assertEquals(listOf(caught, notCaught), state.global)
    }

    @Test
    fun notCaughtFilterKeepsOnlyUncaughtCats() {
        val state = CollectionUiState(signedIn = true, cats = listOf(caught, notCaught), filter = GlobalFilter.NotCaught)

        assertEquals(listOf(notCaught), state.global)
    }

    @Test
    fun notCaughtFilterIsIgnoredForGuest() {
        val guestCat = sampleCat(caughtByMe = null)
        val state = CollectionUiState(signedIn = false, cats = listOf(guestCat), filter = GlobalFilter.NotCaught)

        assertEquals(listOf(guestCat), state.global)
    }
}
