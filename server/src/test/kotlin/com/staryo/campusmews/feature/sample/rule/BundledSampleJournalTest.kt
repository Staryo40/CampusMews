package com.staryo.campusmews.feature.sample.rule

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BundledSampleJournalTest {
    private val journal = sampleJournalOf(javaClass.classLoader.getResource("sample/journal.json")!!.readText())

    @Test
    fun holdsThreePlayersAndEighteenPhotos() {
        assertEquals(listOf("sample", "gajah-mada", "hayam-wuruk"), journal.players.map { it.key })
        assertEquals(18, journal.photos.size)
    }

    @Test
    fun everyPhotoFileIsBundled() {
        for (photo in journal.photos) {
            assertNotNull(javaClass.classLoader.getResource("sample/${photo.file}"), photo.file)
        }
    }

    @Test
    fun everyPhotoNamesKnownPlayersAndCats() {
        val players = journal.players.map { it.key }.toSet()
        val cats = journal.cats.map { it.key }.toSet()

        assertTrue(journal.photos.all { it.player in players })
        assertTrue(journal.photos.flatMap { it.cats }.all { it.cat in cats && (it.firstGuess?.cat ?: it.cat) in cats })
    }

    @Test
    fun groupPhotoHasThreeCats() {
        assertEquals(3, journal.photos.maxOf { it.cats.size })
    }
}
