package com.staryo.campusmews.feature.sample.service

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.feature.account.repository.AccountRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.collection.service.CollectionService
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.feature.sample.repository.SampleRepository
import com.staryo.campusmews.feature.sample.rule.sampleJournalOf
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.storage.LocalImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.awt.image.BufferedImage
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SampleJournalServiceTest {
    private val journal = sampleJournalOf(javaClass.classLoader.getResource("sample/journal.json")!!.readText())
    private lateinit var database: Database
    private lateinit var images: FakeImageStore
    private lateinit var service: SampleJournalService

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        images = FakeImageStore()
        service = SampleJournalService(database, AccountRepository(), CatRepository(), CaptureRepository(), SampleRepository(), images)
    }

    private fun seed() = service.seedIfMissing(journal, { encodeJpeg(BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB)) })

    private fun sampleId() = transaction(database) { AccountRepository().userByOauth(SAMPLE_PROVIDER, "sample")!!.id }

    @Test
    fun seedsOnceThenLeavesItAlone() {
        assertTrue(seed())
        assertFalse(seed())
        assertEquals(18, images.photos.size)
    }

    @Test
    fun samplePlayerHasAJournalWithAFirstGuessAndAGroupPhoto() {
        seed()
        val imageUrls = LocalImageUrls("http://test")
        val catService = CatService(database, CatRepository(), CollectionRepository(), ZoneRepository(), imageUrls)
        val collection = CollectionService(database, CollectionRepository(), catService, imageUrls, ZoneRepository())
        
        val history = collection.history(sampleId())
        val stats = collection.stats(sampleId())
        
        assertEquals(12, history.size)
        assertEquals(11, stats.catsMet)
        assertEquals(2, stats.metMost!!.count)
        assertNotNull(history.single { it.firstGuess != null })
        assertEquals(3, history.maxOf { it.catIds.size })
    }
}
