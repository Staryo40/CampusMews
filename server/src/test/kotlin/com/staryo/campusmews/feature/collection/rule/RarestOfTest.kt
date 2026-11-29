package com.staryo.campusmews.feature.collection.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlin.uuid.Uuid

class RarestOfTest {
    private val gary = Uuid.random()
    private val siOren = Uuid.random()
    private val earlier = listOf(Instant.parse("2026-11-20T03:00:00Z"))
    private val later = listOf(Instant.parse("2026-11-22T03:00:00Z"))

    @Test
    fun fewestPlayersWins() {
        assertEquals(CatTally(siOren, 3), rarestOf(mapOf(gary to later, siOren to earlier), mapOf(gary to 12, siOren to 3)))
    }

    @Test
    fun tieGoesToTheCatMetMostRecently() {
        assertEquals(CatTally(gary, 3), rarestOf(mapOf(gary to later, siOren to earlier), mapOf(gary to 3, siOren to 3)))
    }

    @Test
    fun noCatsGivesNothing() {
        assertNull(rarestOf(emptyMap(), emptyMap()))
    }
}
