package com.staryo.campusmews.feature.collection.service

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.enums.DetectionIdentityState.CONFIRMED
import com.staryo.campusmews.enums.DetectionIdentityState.MATCHED
import com.staryo.campusmews.enums.DetectionIdentityState.SUSPECTED
import com.staryo.campusmews.enums.DetectionIdentityState.WILD
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.capture.FirstGuess
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.player.CatCount
import com.staryo.campusmews.model.player.ZoneCount
import com.staryo.campusmews.storage.LocalImageUrls
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class CollectionServiceTest {
    private lateinit var database: Database
    private lateinit var rows: TestRows
    private lateinit var catService: CatService
    private lateinit var service: CollectionService
    private lateinit var me: Uuid
    private lateinit var other: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        val imageUrls = LocalImageUrls("http://test")
        rows = TestRows(database)
        catService = CatService(database, CatRepository(), CollectionRepository(), ZoneRepository(), imageUrls)
        service = CollectionService(database, CollectionRepository(), catService, imageUrls, ZoneRepository())
        me = rows.user("me")
        other = rows.user("other")
    }

    @Test
    fun hiddenWildCatIsNotCollected() {
        val gary = rows.profile("Gary")
        val hidden = rows.profile()
        val capture = rows.capture(me, "a.jpg")
        rows.detect(capture, gary, MATCHED, revealed = true)
        rows.detect(capture, hidden, WILD, revealed = false)
        
        assertEquals(listOf(gary), service.personalCollection(me).map { it.id })
    }

    @Test
    fun looksLikeCatchIsCollectedButNotInThePublicGallery() {
        val gary = rows.profile("Gary")
        rows.detect(rows.capture(other, "public.jpg"), gary, MATCHED, revealed = true)
        
        val guess = rows.capture(me, "guess.jpg")
        rows.detect(guess, gary, SUSPECTED, revealed = true)

        assertEquals(listOf(gary), service.personalCollection(me).map { it.id })
        assertFalse(guess in catService.detail(gary, me)!!.photos.map { it.captureId })
    }

    @Test
    fun ownNewCatIsVisibleOnlyToItsShooter() {
        val newCat = rows.profile()
        rows.detect(rows.capture(me, "new.jpg"), newCat, WILD, revealed = true)

        assertEquals(listOf(newCat), service.personalCollection(me).map { it.id })
        assertNotNull(catService.detail(newCat, me))
        assertNull(catService.summary(newCat, other))
        assertNull(catService.summary(newCat, null))
    }

    @Test
    fun caughtByMeIsNullForGuestsAndFalseForOthers() {
        val gary = rows.profile("Gary")
        rows.detect(rows.capture(me, "a.jpg"), gary, MATCHED, revealed = true)

        assertEquals(true, catService.summary(gary, me)!!.caughtByMe)
        assertEquals(false, catService.summary(gary, other)!!.caughtByMe)
        assertNull(catService.summary(gary, null)!!.caughtByMe)
    }

    @Test
    fun statsTellCatsMetPhotosZonesAndTheRarest() {
        rows.zone("Labtek V")
        val gary = rows.profile("Gary")
        val abu = rows.profile("Abu")
        rows.detect(rows.capture(me, "a.jpg"), gary, MATCHED, revealed = true)
        rows.detect(rows.capture(me, "b.jpg"), gary, MATCHED, revealed = true)
        rows.detect(rows.capture(me, "c.jpg"), abu, MATCHED, revealed = true)
        rows.detect(rows.capture(other, "d.jpg"), gary, MATCHED, revealed = true)
        rows.detect(rows.capture(me, "e.jpg"), rows.profile(), WILD, revealed = false)

        val stats = service.stats(me)
        assertEquals(2, stats.catsMet)
        assertEquals(3, stats.photosThisWeek)
        assertEquals(3, stats.photosThisMonth)
        assertEquals(listOf(ZoneCount("Labtek V", 3)), stats.zones)
        assertEquals("Labtek V", stats.favouriteZone)
        assertEquals(CatCount(abu, "Abu", 1), stats.rarest)
        assertEquals(1, stats.metMost!!.count)
    }

    @Test
    fun newPlayerHasEmptyStats() {
        val stats = service.stats(me)
        assertEquals(0, stats.catsMet)
        assertNull(stats.metMost)
        assertNull(stats.rarest)
        assertEquals(emptyList(), stats.zones)
        assertNull(stats.favouriteZone)
    }

    @Test
    fun historyCountsShownCatsAndNamesTheRevealedOneNewestFirst() {
        val gary = rows.profile("Gary")
        val abu = rows.profile("Abu")
        rows.detect(rows.capture(other, "abu.jpg"), abu, MATCHED, revealed = true)
        
        val older = rows.capture(me, "older.jpg")
        rows.detect(older, abu, MATCHED, revealed = true)
        
        val newer = rows.capture(me, "newer.jpg")
        rows.detect(newer, gary, MATCHED, revealed = true)
        rows.detect(newer, abu, SUSPECTED, revealed = false)
        rows.detect(newer, rows.profile(), WILD, revealed = false)

        val history = service.history(me)
        assertEquals(listOf(newer, older), history.map { it.captureId })
        assertEquals(2, history.first().catCount)
        assertEquals("Gary", history.first().mainCatName)
        assertTrue(history.first().thumbnailUrl.endsWith("newer.jpg"))
    }

    @Test
    fun historyTellsWhereAndWhichCatsMainFirst() {
        rows.zone("Labtek V")
        val gary = rows.profile("Gary")
        val abu = rows.profile("Abu")
        val photo = rows.capture(me, "photo.jpg")
        rows.detect(photo, abu, SUSPECTED, revealed = false)
        rows.detect(photo, gary, MATCHED, revealed = true)
        transaction(database) { Detections.update({ Detections.profileId eq gary }) { it[boxX2] = 40 } }
        
        val entry = service.history(me).single()
        assertEquals(Box(0, 0, 40, 10), entry.mainBox)
        assertEquals("Labtek V", entry.locationName)
        assertEquals(listOf(gary, abu), entry.catIds)
        assertEquals(RevealTier.MATCHED, entry.mainTier)
        assertNull(entry.firstGuess)
    }

    @Test
    fun historyKeepsTheFirstGuessAfterAMove() {
        val abu = rows.profile("Abu")
        val bubu = rows.profile("Bubu")
        rows.detect(rows.capture(other, "bubu.jpg"), bubu, MATCHED, revealed = true)
        val photo = rows.capture(me, "photo.jpg")
        rows.detect(photo, abu, SUSPECTED, revealed = true)
        transaction(database) {
            Detections.update({ Detections.captureId eq photo }) { it[revealedName] = "Abu" }
            Detections.update({ Detections.captureId eq photo }) {
                it[profileId] = bubu
                it[identityState] = CONFIRMED
            }
        }
        
        val entry = service.history(me).single()
        assertEquals("Bubu", entry.mainCatName)
        assertEquals(RevealTier.MATCHED, entry.mainTier)
        assertEquals(FirstGuess("Abu", RevealTier.SUSPECTED), entry.firstGuess)
    }
}
