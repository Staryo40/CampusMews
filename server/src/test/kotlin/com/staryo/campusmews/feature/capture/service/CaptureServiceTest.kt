package com.staryo.campusmews.feature.capture.service

import com.staryo.campusmews.config.CaptureConfig
import com.staryo.campusmews.config.IdentifierKind
import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures
import com.staryo.campusmews.feature.capture.rule.match.score.FloorPenaltyFormula
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.common.rule.TestImages.image
import com.staryo.campusmews.feature.common.rule.TestImages.jpeg
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.capture.RevealTier
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.storage.LocalImageUrls
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.math.sqrt
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class CaptureServiceTest {
    private val onCampus = GeoLocation(-6.8908, 107.6105)
    private val offCampus = GeoLocation(0.0, 0.0)
    private val photo = jpeg(image(40, 30) { _, _ -> 0x808080 })
    private val box = Box(5, 5, 30, 25)

    private lateinit var database: Database
    private lateinit var rows: TestRows
    private lateinit var identifier: FakeIdentifier
    private lateinit var images: FakeImageStore
    private lateinit var me: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        rows = TestRows(database)
        identifier = FakeIdentifier()
        images = FakeImageStore()
        me = rows.user("me")
    }

    private fun service(geofence: Boolean = true): CaptureService {
        val imageUrls = LocalImageUrls("http://test")
        val catService = CatService(database, CatRepository(), CollectionRepository(), ZoneRepository(), imageUrls)
        val settings = MatchFixtures.settings()
        return CaptureService(
            database = database,
            config = CaptureConfig(IdentifierKind.MOCK, null, geofence),
            identifier = identifier,
            captureRepository = CaptureRepository(),
            catRepository = CatRepository(),
            catService = catService,
            zoneRepository = ZoneRepository(),
            imageStore = images,
            imageUrls = imageUrls,
            matchSettings = settings,
            formula = FloorPenaltyFormula(settings.locationFloorM, settings.locationWeightPer100m),
            cleanupService = CleanupService(CaptureRepository(), CatRepository()),
        )
    }

    private fun vector(cosine: Float) = floatArrayOf(cosine, sqrt(1 - cosine * cosine), 0f)

    private fun cat(
        vector: FloatArray,
        score: Float = 0.9f,
        at: Box = box,
    ) = IdentifiedCat(at, 15, score, vector, "test")

    private fun knownCat(
        name: String,
        state: DetectionIdentityState = DetectionIdentityState.MATCHED,
    ): Uuid =
        transaction(database) {
            val repository = CaptureRepository()
            val profile = CatRepository().createProfile()
            val capture = repository.insertCapture(rows.user("seed-$name"), "seed-$name.jpg", onCampus)
            val detection = repository.insertDetection(capture, box, profile, state, isRevealed = true)
            repository.insertEmbedding(detection, "test", vector(1f))
            profile
        }

    private fun captureCount(): Long = transaction(database) { Captures.selectAll().count() }

    @Test
    fun firstSightingIsANewCat() {
        identifier.cats = listOf(cat(vector(1f)))
        val summary = service().upload(me, photo, onCampus)
        assertEquals(RevealTier.NEW, summary.main.tier)
        assertTrue(summary.others.isEmpty())
        assertEquals(1, images.photos.size)
    }

    @Test
    fun strongMatchRevealsTheKnownCat() {
        val gary = knownCat("gary")
        identifier.cats = listOf(cat(vector(1f)))
        val summary = service().upload(me, photo, onCampus)
        assertEquals(RevealTier.MATCHED, summary.main.tier)
        assertEquals(gary, summary.main.cat.id)
    }

    @Test
    fun middleScoreIsALooksLike() {
        val gary = knownCat("gary")
        identifier.cats = listOf(cat(vector(0.7f)))
        val summary = service().upload(me, photo, onCampus)
        assertEquals(RevealTier.SUSPECTED, summary.main.tier)
        assertEquals(gary, summary.main.cat.id)
    }

    @Test
    fun looksLikeCatchesAreNotMatchedAgainst() {
        knownCat("guess", DetectionIdentityState.SUSPECTED)
        identifier.cats = listOf(cat(vector(1f)))
        assertEquals(RevealTier.NEW, service().upload(me, photo, onCampus).main.tier)
    }

    @Test
    fun matchedCatIsRevealedAndOtherWildCatIsHidden() {
        val gary = knownCat("gary")
        identifier.cats =
            listOf(
                cat(floatArrayOf(0f, 0f, 1f), score = 0.99f, at = Box(0, 0, 10, 10)),
                cat(vector(1f), score = 0.5f, at = Box(20, 0, 30, 10)),
            )
        val summary = service().upload(me, photo, onCampus)
        assertEquals(gary, summary.main.cat.id)
        assertTrue(summary.others.isEmpty())
        val revealed =
            transaction(database) {
                Detections.selectAll().where { Detections.captureId eq summary.captureId }.map { it[Detections.isRevealed] }
            }
        assertEquals(listOf(false, true), revealed.sorted())
    }

    @Test
    fun outsideCampusIsRejectedAndNothingIsStored() {
        identifier.cats = listOf(cat(vector(1f)))
        val error = assertFailsWith<CaptureRejected> { service().upload(me, photo, offCampus) }
        assertEquals(ErrorCode.OUTSIDE_CAMPUS, error.code)
        assertEquals(0, captureCount())
        assertTrue(images.saved.isEmpty())
    }

    @Test
    fun geofenceOffAcceptsAnyLocation() {
        identifier.cats = listOf(cat(vector(1f)))
        service(geofence = false).upload(me, photo, offCampus)
        assertEquals(1, captureCount())
    }

    @Test
    fun photoWithoutCatsIsRejectedAndNothingIsStored() {
        val error = assertFailsWith<CaptureRejected> { service().upload(me, photo, onCampus) }
        assertEquals(ErrorCode.CAPTURE_NOT_PROCESSED, error.code)
        assertEquals(0, captureCount())
        assertTrue(images.saved.isEmpty())
    }

    @Test
    fun failedDatabaseStepDeletesTheSavedImage() {
        identifier.cats = listOf(cat(vector(1f)))
        assertFailsWith<Exception> { service().upload(Uuid.random(), photo, onCampus) }
        assertEquals(1, images.deletedPhotos.size)
        assertTrue(images.saved.isEmpty())
    }

    @Test
    fun summaryIsOnlyForTheShooter() {
        identifier.cats = listOf(cat(vector(1f)))
        val captureId = service().upload(me, photo, onCampus).captureId
        assertEquals(captureId, service().summary(captureId, me)!!.captureId)
        assertNull(service().summary(captureId, rows.user("other")))
    }

    @Test
    fun reopenedSummaryShowsTheCurrentState() {
        knownCat("gary")
        identifier.cats = listOf(cat(vector(0.7f)))
        val captureId = service().upload(me, photo, onCampus).captureId
        transaction(database) {
            Detections.update({ Detections.captureId eq captureId }) { it[identityState] = DetectionIdentityState.CONFIRMED }
        }
        assertEquals(RevealTier.MATCHED, service().summary(captureId, me)!!.main.tier)
    }

    @Test
    fun storesTheCatAndNameRevealedAtUpload() {
        val gary = knownCat("gary")
        identifier.cats = listOf(cat(vector(1f)))
        val summary = service().upload(me, photo, onCampus)
        val stored = transaction(database) { Detections.selectAll().where { Detections.captureId eq summary.captureId }.single() }
        assertEquals(gary, stored[Detections.revealedProfileId])
        assertEquals(DetectionIdentityState.MATCHED, stored[Detections.revealedState])
        assertEquals(summary.main.cat.displayName, stored[Detections.revealedName])
    }

    @Test
    fun retryWithTheSameUploadIdReturnsTheStoredCapture() {
        identifier.cats = listOf(cat(vector(1f)))
        val uploadId = Uuid.random()
        val first = service().upload(me, photo, onCampus, uploadId)
        val retry = service().upload(me, photo, onCampus, uploadId)
        assertEquals(first.captureId, retry.captureId)
        assertEquals(1, captureCount())
        assertEquals(1, images.photos.size)
    }

    @Test
    fun retryIsAnsweredEvenAfterLeavingCampus() {
        identifier.cats = listOf(cat(vector(1f)))
        val uploadId = Uuid.random()
        val first = service().upload(me, photo, onCampus, uploadId)
        assertEquals(first.captureId, service().upload(me, photo, offCampus, uploadId).captureId)
    }

    @Test
    fun sameUploadIdFromAnotherPlayerIsItsOwnCapture() {
        identifier.cats = listOf(cat(vector(1f)))
        val uploadId = Uuid.random()
        service().upload(me, photo, onCampus, uploadId)
        service().upload(rows.user("other"), photo, onCampus, uploadId)
        assertEquals(2, captureCount())
    }

    @Test
    fun uploadsWithoutAnIdAreAlwaysStored() {
        identifier.cats = listOf(cat(vector(1f)))
        service().upload(me, photo, onCampus)
        service().upload(me, photo, onCampus)
        assertEquals(2, captureCount())
    }

    @Test
    fun firstPhotoOfACatIsMetOnceWithNoFirstGuess() {
        identifier.cats = listOf(cat(vector(1f)))
        val main = service().upload(me, photo, onCampus).main
        assertEquals(1, main.timesMet)
        assertEquals(false, main.metAgainToday)
        assertNull(main.firstGuess)
    }

    @Test
    fun secondPhotoTheSameDayIsMetAgainToday() {
        knownCat("gary")
        identifier.cats = listOf(cat(vector(1f)))
        val first = service().upload(me, photo, onCampus)
        val second = service().upload(me, photo, onCampus).main
        assertEquals(1, second.timesMet)
        assertEquals(true, second.metAgainToday)
        assertEquals(first.takenAt, second.firstMetAt)
    }

    @Test
    fun photoMovedToAnotherCatShowsTheFirstGuess() {
        val gary = knownCat("gary")
        val bubu = knownCat("bubu")
        identifier.cats = listOf(cat(vector(1f)))
        val upload = service().upload(me, photo, onCampus)
        val garyName = upload.main.cat.displayName
        transaction(database) {
            Detections.update({ Detections.captureId eq upload.captureId }) {
                it[profileId] = if (upload.main.cat.id == gary) bubu else gary
                it[identityState] = DetectionIdentityState.CONFIRMED
            }
        }
        val recap = service().summary(upload.captureId, me)!!.main
        assertEquals(garyName, recap.firstGuess!!.name)
        assertEquals(upload.main.tier, recap.firstGuess!!.tier)
    }

    @Test
    fun deletingYourPhotoRemovesItAndItsImage() {
        identifier.cats = listOf(cat(vector(1f)))
        val upload = service().upload(me, photo, onCampus)
        val imageKey = images.photos.single()

        assertTrue(service().delete(upload.captureId, me))
        assertEquals(0, captureCount())
        assertEquals(listOf(imageKey), images.deletedPhotos)
    }

    @Test
    fun someoneElsesPhotoCannotBeDeleted() {
        identifier.cats = listOf(cat(vector(1f)))
        val upload = service().upload(me, photo, onCampus)

        assertFalse(service().delete(upload.captureId, rows.user("other")))
        assertFalse(service().delete(Uuid.random(), me))
        assertEquals(1, captureCount())
        assertTrue(images.deleted.isEmpty())
    }

    @Test
    fun catWhoseOnlyPhotoItWasDisappears() {
        identifier.cats = listOf(cat(vector(1f)))
        val upload = service().upload(me, photo, onCampus)

        service().delete(upload.captureId, me)
        assertNull(transaction(database) { CatRepository().profile(upload.main.cat.id) })
    }

    @Test
    fun catWithOtherPhotosStaysAndItsCoverFallsBack() {
        val gary = knownCat("gary")
        identifier.cats = listOf(cat(vector(1f)))
        val upload = service().upload(me, photo, onCampus)
        transaction(database) { CatProfiles.update({ CatProfiles.id eq gary }) { it[coverCaptureId] = upload.captureId } }

        service().delete(upload.captureId, me)
        val profile = transaction(database) { CatRepository().profile(gary) }
        assertNotNull(profile)
        assertNull(profile.coverCaptureId)
    }
}
