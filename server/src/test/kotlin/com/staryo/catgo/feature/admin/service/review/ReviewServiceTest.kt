package com.staryo.catgo.feature.admin.service.review

import com.staryo.catgo.db.TestDatabase
import com.staryo.catgo.enums.DetectionIdentityState
import com.staryo.catgo.feature.admin.AdminRows
import com.staryo.catgo.feature.admin.repository.AdminRepository
import com.staryo.catgo.feature.cat.repository.CatRepository
import com.staryo.catgo.feature.capture.rule.match.MatchFixtures
import com.staryo.catgo.feature.capture.rule.match.score.FloorPenaltyFormula
import com.staryo.catgo.feature.capture.service.FakeIdentifier
import com.staryo.catgo.feature.zone.repository.ZoneRepository
import com.staryo.catgo.storage.LocalImageUrls
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ReviewServiceTest {
    private lateinit var rows: AdminRows
    private lateinit var service: ReviewService

    @BeforeTest
    fun setUp() {
        val database = TestDatabase.fresh()
        val settings = MatchFixtures.settings()
        rows = AdminRows(database)
        service = ReviewService(
            database = database,
            adminRepository = AdminRepository(),
            catRepository = CatRepository(),
            zoneRepository = ZoneRepository(),
            identifier = FakeIdentifier(),
            imageUrls = LocalImageUrls("http://test"),
            matchSettings = settings,
            formula = FloorPenaltyFormula(settings.locationFloorM, settings.locationWeightPer100m),
        )
    }

    @Test
    fun queueHoldsUnconfirmedDetectionsLowestScoreFirst() {
        val gary = rows.profile("Gary")
        rows.photo(gary, DetectionIdentityState.CONFIRMED, rows.vector(1f))
        val close = rows.photo(rows.profile(), DetectionIdentityState.WILD, rows.vector(0.95f))
        val far = rows.photo(rows.profile(), DetectionIdentityState.WILD, rows.vector(0.2f))

        assertEquals(listOf(far.detectionId, close.detectionId), service.queue().map { it.detectionId })
    }

    @Test
    fun aDetectionIsNeverSuggestedToItself() {
        rows.photo(rows.profile("Gary"), DetectionIdentityState.CONFIRMED)
        val lonely = rows.profile()
        rows.photo(lonely, DetectionIdentityState.WILD)

        val item = service.queue().single()
        assertFalse(lonely in item.suggestions.map { it.profileId })
    }

    @Test
    fun establishedProfileWinsANearTieAndShowsItsSightings() {
        val established = rows.profile("Gary")
        repeat(5) { rows.photo(established, DetectionIdentityState.CONFIRMED, rows.vector(0.97f)) }
        val duplicate = rows.profile()
        rows.photo(duplicate, DetectionIdentityState.CONFIRMED, rows.vector(0.99f))
        rows.photo(rows.profile(), DetectionIdentityState.WILD, rows.vector(1f))

        val top = service.queue().single().suggestions.first()
        assertEquals(established, top.profileId)
        assertEquals(5, top.sightings)
        assertEquals("Gary", top.name)
    }
}
