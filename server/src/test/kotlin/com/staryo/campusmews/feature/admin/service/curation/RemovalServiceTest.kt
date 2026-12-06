package com.staryo.campusmews.feature.admin.service.curation

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import com.staryo.campusmews.db.table.Embeddings
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.service.FakeImageStore
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class RemovalServiceTest {
    private val captures = CaptureRepository()
    private val cats = CatRepository()

    private lateinit var database: Database
    private lateinit var rows: TestRows
    private lateinit var images: FakeImageStore
    private lateinit var service: RemovalService
    private lateinit var me: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        rows = TestRows(database)
        images = FakeImageStore()
        service = RemovalService(database, captures, CleanupService(captures, cats), images)
        me = rows.user("me")
    }

    private fun capture(key: String): Uuid =
        transaction(database) {
            captures.insertCapture(me, key, GeoLocation(-6.8915, 107.6107))
        }

    private fun detect(
        capture: Uuid,
        profile: Uuid,
    ): Uuid =
        transaction(database) {
            val detection = captures.insertDetection(capture, Box(0, 0, 10, 10), profile, DetectionIdentityState.MATCHED, isRevealed = true)
            captures.insertEmbedding(detection, "test", floatArrayOf(1f, 0f, 0f))

            detection
        }

    private fun captureExists(id: Uuid) = transaction(database) { Captures.selectAll().where { Captures.id eq id }.count() > 0 }

    private fun profileExists(id: Uuid) = transaction(database) { CatProfiles.selectAll().where { CatProfiles.id eq id }.count() > 0 }

    @Test
    fun removingOneOfTwoCatsKeepsTheCapture() {
        val photo = capture("two.jpg")
        val first = detect(photo, rows.profile())
        detect(photo, rows.profile())

        assertTrue(service.removeDetection(first))
        assertTrue(captureExists(photo))
        assertTrue(images.deleted.isEmpty())
    }

    @Test
    fun removingTheLastCatDeletesTheCaptureAndItsImage() {
        val photo = capture("captures/one.jpg")
        val only = detect(photo, rows.profile())

        service.removeDetection(only)
        assertFalse(captureExists(photo))
        assertEquals(listOf("captures/one.jpg"), images.deletedPhotos)
    }

    @Test
    fun profileWithNothingLeftIsDeleted() {
        val cat = rows.profile()
        service.removeDetection(detect(capture("a.jpg"), cat))
        assertFalse(profileExists(cat))
    }

    @Test
    fun profileWithOtherPhotosStays() {
        val cat = rows.profile()
        val first = detect(capture("a.jpg"), cat)
        detect(capture("b.jpg"), cat)

        service.removeDetection(first)
        assertTrue(profileExists(cat))
    }

    @Test
    fun embeddingGoesWithTheDetection() {
        val detection = detect(capture("a.jpg"), rows.profile())
        service.removeDetection(detection)
        assertEquals(0, transaction(database) { Embeddings.selectAll().count() })
    }

    @Test
    fun coverOnADeletedCaptureIsCleared() {
        val cat = rows.profile()
        val coverPhoto = capture("cover.jpg")
        val onCover = detect(coverPhoto, cat)
        detect(capture("other.jpg"), cat)
        transaction(database) { CatProfiles.update({ CatProfiles.id eq cat }) { it[coverCaptureId] = coverPhoto } }

        service.removeDetection(onCover)
        assertNull(transaction(database) { cats.profile(cat)!!.coverCaptureId })
    }

    @Test
    fun unknownDetectionChangesNothing() {
        val photo = capture("a.jpg")
        detect(photo, rows.profile())

        assertFalse(service.removeDetection(Uuid.random()))
        assertTrue(captureExists(photo))
    }
}
