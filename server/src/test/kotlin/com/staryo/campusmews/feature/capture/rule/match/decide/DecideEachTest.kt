package com.staryo.campusmews.feature.capture.rule.match.decide

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures.catA
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures.catB
import com.staryo.campusmews.feature.capture.rule.match.MatchFixtures.settings
import com.staryo.campusmews.feature.capture.rule.match.rank.ProfileScore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class DecideEachTest {
    private fun score(
        profile: Uuid,
        score: Double,
    ) = ProfileScore(profile, score, score, 0.0)

    @Test
    fun differentCatsAreDecidedAsAlone() {
        val decisions = decideEach(listOf(listOf(score(catA, 0.9)), listOf(score(catB, 0.7))), settings())

        assertEquals(
            listOf(
                MatchDecision(DetectionIdentityState.MATCHED, catA, 0.9),
                MatchDecision(DetectionIdentityState.SUSPECTED, catB, 0.7),
            ),
            decisions,
        )
    }

    @Test
    fun theBestBoxKeepsACatTheOtherTakesItsNextOne() {
        val weaker = listOf(score(catA, 0.85), score(catB, 0.82))
        val stronger = listOf(score(catA, 0.95), score(catB, 0.5))

        val decisions = decideEach(listOf(weaker, stronger), settings())

        assertEquals(MatchDecision(DetectionIdentityState.MATCHED, catB, 0.82), decisions[0])
        assertEquals(MatchDecision(DetectionIdentityState.MATCHED, catA, 0.95), decisions[1])
    }

    @Test
    fun aBoxWithNoOtherCatCloseEnoughIsNew() {
        val weaker = listOf(score(catA, 0.85), score(catB, 0.4))
        val stronger = listOf(score(catA, 0.95))

        val decisions = decideEach(listOf(weaker, stronger), settings())

        assertEquals(MatchDecision(DetectionIdentityState.WILD, null, 0.85), decisions[0])
        assertEquals(catA, decisions[1].profileId)
    }

    @Test
    fun aNextCatOnlyGoodEnoughToAskIsAsked() {
        val weaker = listOf(score(catA, 0.9), score(catB, 0.7))
        val stronger = listOf(score(catA, 0.95))

        assertEquals(MatchDecision(DetectionIdentityState.SUSPECTED, catB, 0.7), decideEach(listOf(weaker, stronger), settings())[0])
    }

    @Test
    fun oneBoxIsDecidedLikeDecide() {
        val ranking = listOf(score(catA, 0.7), score(catB, 0.6))

        assertEquals(listOf(decide(ranking, settings())), decideEach(listOf(ranking), settings()))
        assertEquals(listOf(decide(emptyList(), settings())), decideEach(listOf(emptyList()), settings()))
    }
}
