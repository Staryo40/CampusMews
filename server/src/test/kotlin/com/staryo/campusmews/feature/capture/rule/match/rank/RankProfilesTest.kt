package com.staryo.campusmews.feature.capture.rule.match.rank

import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures.catA
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures.catB
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures.settings
import com.staryo.campusmews.feature.capture.rule.match.score.FloorPenaltyFormula
import com.staryo.campusmews.model.common.GeoLocation
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RankProfilesTest {
    private val here = GeoLocation(-6.8915, 107.6107)
    private val farAway = GeoLocation(here.lat + 300 / 111_195.0, here.lon)
    private val query = floatArrayOf(1f, 0f, 0f)
    private val formula = FloorPenaltyFormula(floorM = 30.0, weightPer100m = 0.1)

    private fun vector(cosine: Float) = floatArrayOf(cosine, sqrt(1 - cosine * cosine), 0f)

    private fun rank(gallery: List<GalleryEntry>) = rankProfiles(query, here, gallery, settings(), formula)

    @Test
    fun oneScorePerProfile() {
        val gallery =
            listOf(
                GalleryEntry(catA, vector(0.9f), here),
                GalleryEntry(catA, vector(0.5f), here),
                GalleryEntry(catB, vector(0.7f), here),
            )
        assertEquals(setOf(catA, catB), rank(gallery).map { it.profileId }.toSet())
        assertEquals(2, rank(gallery).size)
    }

    @Test
    fun bestProfileFirst() {
        val gallery = listOf(GalleryEntry(catB, vector(0.3f), here), GalleryEntry(catA, vector(0.95f), here))
        assertEquals(listOf(catA, catB), rank(gallery).map { it.profileId })
    }

    @Test
    fun distanceIsNearestSighting() {
        val gallery = listOf(GalleryEntry(catA, vector(0.9f), farAway), GalleryEntry(catA, vector(0.9f), here))
        assertEquals(0.0, rank(gallery).single().distanceM, 1e-6)
    }

    @Test
    fun strongMatchFarAwayStillBeatsWeakMatchNearby() {
        val gallery = listOf(GalleryEntry(catA, vector(0.95f), farAway), GalleryEntry(catB, vector(0.6f), here))
        val ranking = rank(gallery)
        assertEquals(catA, ranking.first().profileId)
        assertTrue(ranking.first().distanceM > 290)
    }

    @Test
    fun emptyGalleryGivesEmptyRanking() {
        assertTrue(rank(emptyList()).isEmpty())
    }
}
