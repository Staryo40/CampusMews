package com.staryo.campusmews.feature.collection.rule

import kotlin.test.Test
import kotlin.test.assertEquals

class ZoneTalliesOfTest {
    @Test
    fun mostPhotosFirstThenByName() {
        val tallies = zoneTalliesOf(listOf("Labtek VI", "Labtek V", "CC Barat", "Labtek V", "CC Barat", "Labtek V"))
        
        assertEquals(listOf(ZoneTally("Labtek V", 3), ZoneTally("CC Barat", 2), ZoneTally("Labtek VI", 1)), tallies)
    }

    @Test
    fun photosOutsideAnyZoneAreLeftOut() {
        assertEquals(listOf(ZoneTally("Labtek V", 1)), zoneTalliesOf(listOf(null, "Labtek V", null)))
    }
}
