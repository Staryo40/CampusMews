package com.staryo.campusmews.feature.cat.service

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Users
import com.staryo.campusmews.db.table.Zones
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.enums.DetectionIdentityState.MATCHED
import com.staryo.campusmews.enums.DetectionIdentityState.WILD
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.storage.LocalImageUrls
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertReturning
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.uuid.Uuid

class CatServiceTest {
    private lateinit var database: Database
    private lateinit var service: CatService
    private lateinit var shooter: Uuid

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        service = CatService(database, CatRepository(), CollectionRepository(), ZoneRepository(), LocalImageUrls("http://test"))
        shooter = transaction(database) { Users.insertReturning(listOf(Users.id)) { it[username] = "somemeancat" }.single()[Users.id] }
    }

    private fun profile(name: String? = null): Uuid =
        transaction(database) {
            CatProfiles.insertReturning(listOf(CatProfiles.id)) { it[CatProfiles.name] = name }.single()[CatProfiles.id]
        }

    private fun capture(
        key: String,
        lat: Double = -6.8915,
        lon: Double = 107.6107,
    ): Uuid =
        transaction(database) {
            Captures
                .insertReturning(listOf(Captures.id)) {
                    it[shooterId] = shooter
                    it[imageKey] = key
                    it[Captures.lat] = lat
                    it[Captures.lon] = lon
                }.single()[Captures.id]
        }

    private fun detect(
        capture: Uuid,
        profile: Uuid,
        state: DetectionIdentityState = MATCHED,
        box: Box = Box(0, 0, 10, 10),
    ) = transaction(database) {
        Detections.insert {
            it[captureId] = capture
            it[boxX1] = box.x1
            it[boxY1] = box.y1
            it[boxX2] = box.x2
            it[boxY2] = box.y2
            it[profileId] = profile
            it[identityState] = state
            it[isRevealed] = true
            it[revealedProfileId] = profile
            it[revealedState] = state
        }
    }

    private fun zone(name: String) =
        transaction(database) {
            Zones.insert {
                it[Zones.name] = name
                it[shape] =
                    Json.parseToJsonElement(
                        """{"type":"Polygon","coordinates":[[[107.6,-6.9],[107.62,-6.9],[107.62,-6.88],[107.6,-6.88],[107.6,-6.9]]]}""",
                    )
            }
        }

    @Test
    fun catWithoutPublicPhotosIsNotListed() {
        val hidden = profile()
        detect(capture("a.jpg"), hidden, WILD)

        val shown = profile()
        detect(capture("b.jpg"), shown, MATCHED)

        assertEquals(listOf(shown), service.summaries(null).map { it.id })
        assertNull(service.summary(hidden, null))
    }

    @Test
    fun yourOwnWildCatIsUnconfirmedAndAPublicCatIsConfirmed() {
        val wild = profile()
        detect(capture("a.jpg"), wild, WILD)
        val known = profile()
        detect(capture("b.jpg"), known, MATCHED)

        assertEquals(false, service.summary(wild, shooter)!!.confirmed)
        assertEquals(true, service.summary(known, shooter)!!.confirmed)
    }

    @Test
    fun unnamedCatGetsCreationNumberAndZone() {
        zone("Labtek V")

        val first = profile()
        detect(capture("a.jpg"), first)

        val second = profile()
        detect(capture("b.jpg"), second)

        assertEquals("Cat 2 · Labtek V", service.summary(second, null)!!.displayName)
    }

    @Test
    fun numberStaysWhenAnEarlierCatIsDeleted() {
        zone("Labtek V")
        val first = profile()
        val second = profile()
        detect(capture("b.jpg"), second)
        transaction(database) { CatProfiles.deleteWhere { CatProfiles.id eq first } }

        assertEquals("Cat 2 · Labtek V", service.summary(second, null)!!.displayName)
    }

    @Test
    fun namedCatUsesItsName() {
        val gary = profile("Gary")
        detect(capture("a.jpg"), gary)
        assertEquals("Gary", service.summary(gary, null)!!.displayName)
    }

    @Test
    fun coverIsPhotoWithFewestDetections() {
        val cat = profile()
        val other = profile()
        val crowded = capture("crowded.jpg")
        detect(crowded, cat)
        detect(crowded, other)
        detect(capture("solo.jpg"), cat)
        assertEquals("http://test/images/solo.jpg", service.summary(cat, null)!!.coverUrl)
    }

    @Test
    fun coverThumbIsTheCoversThumbnail() {
        val cat = profile()
        detect(capture("solo.jpg"), cat)
        assertEquals("http://test/images/thumbs/solo.jpg", service.summary(cat, null)!!.coverThumbUrl)
    }

    @Test
    fun coverBoxIsTheCatsOwnBoxInTheCover() {
        val cat = profile()
        val other = profile()
        val photo = capture("pair.jpg")
        detect(photo, other, box = Box(500, 500, 700, 700))
        detect(photo, cat, box = Box(40, 60, 240, 300))
        assertEquals(Box(40, 60, 240, 300), service.summary(cat, null)!!.coverBox)
    }

    @Test
    fun chosenCoverIsUsedWhenSet() {
        val cat = profile()
        val crowded = capture("crowded.jpg")
        detect(crowded, cat)
        detect(crowded, profile())
        detect(capture("solo.jpg"), cat)
        transaction(database) { CatProfiles.update({ CatProfiles.id eq cat }) { it[coverCaptureId] = crowded } }
        assertEquals("http://test/images/crowded.jpg", service.summary(cat, null)!!.coverUrl)
    }

    @Test
    fun detailListsCoverFirstThenNewestOnce() {
        val cat = profile()
        val first = capture("first.jpg")
        detect(first, cat)
        detect(first, cat)
        val second = capture("second.jpg")
        detect(second, cat)
        val third = capture("third.jpg")
        detect(third, cat)
        transaction(database) { CatProfiles.update({ CatProfiles.id eq cat }) { it[coverCaptureId] = second } }
        assertEquals(listOf(second, third, first), service.detail(cat, null)!!.photos.map { it.captureId })
    }

    @Test
    fun detailTellsWhoTookEachPhotoAndWhere() {
        zone("Labtek V")
        val gary = profile("Gary")
        detect(capture("a.jpg"), gary)

        val photo = service.detail(gary, null)!!.photos.single()
        assertEquals("Labtek V", photo.locationName)
        assertEquals(shooter, photo.takenBy!!.id)
        assertEquals("somemeancat", photo.takenBy!!.username)
    }

    @Test
    fun deletedPlayersPhotosHaveNoTaker() {
        val gary = profile("Gary")
        detect(capture("a.jpg"), gary)
        transaction(database) { Users.update({ Users.id eq shooter }) { it[username] = null } }

        assertNull(
            service
                .detail(gary, null)!!
                .photos
                .single()
                .takenBy,
        )
    }

    @Test
    fun timesMetIsHiddenFromGuestsAndZeroWhenNotMet() {
        val gary = profile("Gary")
        detect(capture("a.jpg"), gary)
        val stranger = transaction(database) { Users.insertReturning(listOf(Users.id)) { it[username] = "stranger" }.single()[Users.id] }

        assertNull(service.summary(gary, null)!!.timesMet)
        assertEquals(0, service.summary(gary, stranger)!!.timesMet)
    }

    @Test
    fun timesMetCountsTheDaysTheViewerMetTheCat() {
        val gary = profile("Gary")
        val yesterday = capture("a.jpg")
        detect(yesterday, gary)
        detect(capture("b.jpg"), gary)
        detect(capture("c.jpg"), gary)
        transaction(database) { Captures.update({ Captures.id eq yesterday }) { it[takenAt] = Clock.System.now() - 1.days } }

        assertEquals(2, service.summary(gary, shooter)!!.timesMet)
    }
}
