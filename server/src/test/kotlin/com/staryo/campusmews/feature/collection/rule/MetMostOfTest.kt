package com.staryo.campusmews.feature.collection.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class MetMostOfTest {
    private val gary = Uuid.random()
    private val abu = Uuid.random()

    @Test
    fun mostDaysWinsOverMostPhotos() {
        val burst = List(6) { Instant.parse("2026-11-20T03:0$it:00Z") }
        val twoDays = listOf(Instant.parse("2026-11-20T03:00:00Z"), Instant.parse("2026-11-21T03:00:00Z"))
        
        assertEquals(CatTally(abu, 2), metMostOf(mapOf(gary to burst, abu to twoDays)))
    }

    @Test
    fun tieGoesToTheCatMetMostRecently() {
        val earlier = listOf(Instant.parse("2026-11-20T03:00:00Z"))
        val later = listOf(Instant.parse("2026-11-22T03:00:00Z"))
        
        assertEquals(CatTally(abu, 1), metMostOf(mapOf(gary to earlier, abu to later)))
    }

    @Test
    fun noCatsGivesNothing() {
        assertNull(metMostOf(emptyMap()))
    }
}
