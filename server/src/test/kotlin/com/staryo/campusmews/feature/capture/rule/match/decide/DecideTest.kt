package com.staryo.campusmews.feature.capture.rule.match.decide

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures.catA
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures.settings
import com.staryo.campusmews.feature.capture.rule.match.rank.ProfileScore
import com.staryo.campusmews.feature.capture.rule.match.score.MatchAggregation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DecideTest {
    private fun ranking(score: Double) = listOf(ProfileScore(catA, score, score, 0.0))

    @Test
    fun aboveStrictThresholdIsMatched() {
        assertEquals(MatchDecision(DetectionIdentityState.MATCHED, catA, 0.85), decide(ranking(0.85), settings()))
    }

    @Test
    fun exactlyAtThresholdCounts() {
        assertEquals(DetectionIdentityState.MATCHED, decide(ranking(0.8), settings()).state)
        assertEquals(DetectionIdentityState.SUSPECTED, decide(ranking(0.66), settings()).state)
    }

    @Test
    fun betweenThresholdsIsSuspected() {
        assertEquals(MatchDecision(DetectionIdentityState.SUSPECTED, catA, 0.7), decide(ranking(0.7), settings()))
    }

    @Test
    fun belowAskThresholdIsWildWithoutProfile() {
        assertEquals(MatchDecision(DetectionIdentityState.WILD, null, 0.5), decide(ranking(0.5), settings()))
    }

    @Test
    fun emptyRankingIsWild() {
        val decision = decide(emptyList(), settings())
        assertEquals(DetectionIdentityState.WILD, decision.state)
        assertNull(decision.profileId)
        assertNull(decision.bestScore)
    }

    @Test
    fun usesThresholdsOfConfiguredAggregation() {
        assertEquals(DetectionIdentityState.SUSPECTED, decide(ranking(0.77), settings(MatchAggregation.MAX)).state)
        assertEquals(DetectionIdentityState.MATCHED, decide(ranking(0.77), settings(MatchAggregation.SOFT_MAX)).state)
    }
}
