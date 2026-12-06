package com.staryo.campusmews.feature.capture.rule.reveal

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.enums.DetectionIdentityState.CONFIRMED
import com.staryo.campusmews.enums.DetectionIdentityState.MATCHED
import com.staryo.campusmews.enums.DetectionIdentityState.SUSPECTED
import com.staryo.campusmews.enums.DetectionIdentityState.WILD
import com.staryo.campusmews.feature.capture.rule.match.decide.MatchDecision
import com.staryo.campusmews.model.common.Box
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class PlanRevealTest {
    private var nextX = 0

    private fun outcome(
        state: DetectionIdentityState,
        matchScore: Double,
        detectorScore: Float = 0.9f,
    ): DetectionOutcome {
        val profile = if (state == WILD) null else Uuid.random()
        val x = nextX++ * 10

        return DetectionOutcome(Box(x, 0, x + 5, 5), detectorScore, MatchDecision(state, profile, matchScore))
    }

    @Test
    fun noOutcomesGivesNoPlan() {
        assertNull(planReveal(emptyList()))
    }

    @Test
    fun singleCatIsMain() {
        val cat = outcome(WILD, 0.3)
        val plan = planReveal(listOf(cat))!!
        assertEquals(cat, plan.main)
        assertEquals(1, plan.catCount)
    }

    @Test
    fun matchedBeatsSuspectedBeatsWild() {
        val wild = outcome(WILD, 0.5, detectorScore = 0.99f)
        val suspected = outcome(SUSPECTED, 0.7)
        val matched = outcome(MATCHED, 0.81)
        val plan = planReveal(listOf(wild, suspected, matched))!!
        assertEquals(matched, plan.main)
        assertEquals(listOf(suspected), plan.shown)
        assertEquals(listOf(wild), plan.hidden)
    }

    @Test
    fun matchedCatsOrderedByMatchScore() {
        val lower = outcome(MATCHED, 0.85)
        val higher = outcome(MATCHED, 0.9)
        val plan = planReveal(listOf(lower, higher))!!
        assertEquals(higher, plan.main)
        assertEquals(listOf(lower), plan.shown)
    }

    @Test
    fun wildCatsOrderedByDetectorScore() {
        val weak = outcome(WILD, 0.6, detectorScore = 0.6f)
        val strong = outcome(WILD, 0.2, detectorScore = 0.9f)
        val plan = planReveal(listOf(weak, strong))!!
        assertEquals(strong, plan.main)
        assertEquals(listOf(weak), plan.hidden)
    }

    @Test
    fun catCountIncludesOnlyShownCats() {
        val plan = planReveal(listOf(outcome(MATCHED, 0.9), outcome(SUSPECTED, 0.7), outcome(WILD, 0.4), outcome(WILD, 0.3)))!!
        assertEquals(2, plan.catCount)
        assertEquals(2, plan.hidden.size)
    }

    @Test
    fun confirmedRanksWithMatched() {
        val confirmed = outcome(CONFIRMED, 0.95)
        val suspected = outcome(SUSPECTED, 0.75)
        assertEquals(confirmed, planReveal(listOf(suspected, confirmed))!!.main)
    }
}
