package com.staryo.campusmews.feature.admin.rule

import com.staryo.campusmews.feature.capture.rule.match.rank.ProfileScore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class RankSuggestionsTest {
    private val single = Uuid.parse("00000000-0000-0000-0000-000000000001")
    private val established = Uuid.parse("00000000-0000-0000-0000-000000000002")
    private val far = Uuid.parse("00000000-0000-0000-0000-000000000003")

    private fun candidate(
        id: Uuid,
        score: Double,
        sightings: Int,
    ) = SuggestionCandidate(ProfileScore(id, score, score, 0.0), sightings)

    @Test
    fun nearTieGoesToTheProfileWithMoreSightings() {
        val ranked = rankSuggestions(listOf(candidate(single, 0.95, 1), candidate(established, 0.93, 12)), band = 0.03)
        assertEquals(listOf(established, single), ranked.map { it.score.profileId })
    }

    @Test
    fun candidatesOutsideTheBandKeepScoreOrder() {
        val ranked =
            rankSuggestions(
                listOf(candidate(far, 0.70, 50), candidate(single, 0.95, 1), candidate(established, 0.80, 20)),
                band = 0.03,
            )
        assertEquals(listOf(single, established, far), ranked.map { it.score.profileId })
    }

    @Test
    fun noCandidatesGiveNoSuggestions() {
        assertTrue(rankSuggestions(emptyList(), band = 0.03).isEmpty())
    }
}
