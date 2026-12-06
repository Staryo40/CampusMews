package com.staryo.campusmews.feature.admin.service.curation

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.admin.AdminRows
import com.staryo.campusmews.feature.admin.repository.AdminRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.common.service.CleanupService
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class CurationServiceTest {
    private val captures = CaptureRepository()
    private val cats = CatRepository()

    private lateinit var database: Database
    private lateinit var rows: AdminRows
    private lateinit var service: CurationService

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        rows = AdminRows(database)
        service =
            CurationService(
                database,
                AdminRepository(),
                captures,
                cats,
                CleanupService(captures, cats),
            )
    }

    private fun stateOf(detection: Uuid) =
        transaction(database) {
            captures.detectionsOf(captureOf(detection)).single { it.id == detection }.state
        }

    private fun captureOf(detection: Uuid) = transaction(database) { captures.detectionOwner(detection)!!.captureId }

    private fun profileOf(detection: Uuid) = transaction(database) { captures.detectionOwner(detection)!!.profileId }

    private fun exists(profile: Uuid) = transaction(database) { cats.profile(profile) != null }

    @Test
    fun confirmMarksTheDetectionConfirmed() {
        val photo = rows.photo(rows.profile(), DetectionIdentityState.WILD)
        assertTrue(service.confirm(photo.detectionId))
        assertEquals(DetectionIdentityState.CONFIRMED, stateOf(photo.detectionId))
    }

    @Test
    fun moveConfirmsAndDeletesTheEmptiedProfile() {
        val gary = rows.profile("Gary")
        val duplicate = rows.profile()
        val photo = rows.photo(duplicate, DetectionIdentityState.WILD)

        assertTrue(service.move(photo.detectionId, gary))
        assertEquals(gary, profileOf(photo.detectionId))
        assertEquals(DetectionIdentityState.CONFIRMED, stateOf(photo.detectionId))
        assertFalse(exists(duplicate))
    }

    @Test
    fun newCatSplitsTheDetectionIntoItsOwnConfirmedProfile() {
        val gary = rows.profile("Gary")
        rows.photo(gary)
        val wrong = rows.photo(gary)

        val newCat = assertNotNull(service.newCat(wrong.detectionId))
        assertEquals(newCat, profileOf(wrong.detectionId))
        assertEquals(DetectionIdentityState.CONFIRMED, stateOf(wrong.detectionId))
        assertTrue(exists(gary))
    }

    @Test
    fun mergeKeepsTheTargetAndConfirmsOnlyTheMovedPhotos() {
        val target = rows.profile("Gary")
        val targetPhoto = rows.photo(target, DetectionIdentityState.MATCHED)
        val source = rows.profile("Duplicate")
        val sourcePhoto = rows.photo(source, DetectionIdentityState.WILD)
        transaction(database) { AdminRepository().setCover(target, targetPhoto.captureId) }

        assertTrue(service.merge(source, target))
        assertFalse(exists(source))
        assertEquals(target, profileOf(sourcePhoto.detectionId))
        assertEquals(DetectionIdentityState.CONFIRMED, stateOf(sourcePhoto.detectionId))
        assertEquals(DetectionIdentityState.MATCHED, stateOf(targetPhoto.detectionId))
        val kept = transaction(database) { cats.profile(target)!! }
        assertEquals("Gary", kept.name)
        assertEquals(targetPhoto.captureId, kept.coverCaptureId)
    }

    @Test
    fun mergingACatIntoItselfIsRefused() {
        val gary = rows.profile("Gary")
        assertFalse(service.merge(gary, gary))
    }

    @Test
    fun renameTrimsAndABlankNameClearsIt() {
        val cat = rows.profile()
        service.rename(cat, "  Gary  ")
        assertEquals("Gary", transaction(database) { cats.profile(cat)!!.name })
        service.rename(cat, "   ")
        assertNull(transaction(database) { cats.profile(cat)!!.name })
    }

    @Test
    fun thumbnailMustBeAPhotoOfThatCat() {
        val gary = rows.profile("Gary")
        val own = rows.photo(gary)
        val other = rows.photo(rows.profile())

        assertFalse(service.setThumbnail(gary, other.captureId))
        assertTrue(service.setThumbnail(gary, own.captureId))
        assertEquals(own.captureId, transaction(database) { cats.profile(gary)!!.coverCaptureId })
    }
}
