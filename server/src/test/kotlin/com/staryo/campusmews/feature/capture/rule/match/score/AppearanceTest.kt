package com.staryo.campusmews.feature.capture.rule.match.score

import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AppearanceTest {
    private val query = floatArrayOf(1f, 0f, 0f)
    private val same = floatArrayOf(1f, 0f, 0f)
    private val perpendicular = floatArrayOf(0f, 1f, 0f)

    @Test
    fun maxPicksBestSingleMatch() {
        assertEquals(1.0, appearance(query, listOf(perpendicular, same), MatchAggregation.MAX, 0.05), 1e-9)
    }

    @Test
    fun meanUsesCosineToMeanVector() {
        assertEquals(1 / sqrt(2.0), appearance(query, listOf(same, perpendicular), MatchAggregation.MEAN, 0.05), 1e-9)
    }

    @Test
    fun softMaxLiesBetweenMeanAndMax() {
        val score = appearance(query, listOf(same, perpendicular), MatchAggregation.SOFT_MAX, 0.5)
        assertTrue(score > 0.5 && score < 1.0, "soft max $score")
    }

    @Test
    fun softMaxWithTinyTemperatureApproachesMax() {
        assertEquals(1.0, appearance(query, listOf(same, perpendicular), MatchAggregation.SOFT_MAX, 0.001), 0.01)
    }

    @Test
    fun softMaxStaysFiniteWithTinyTemperature() {
        val close = floatArrayOf(0.999f, sqrt(1 - 0.999f * 0.999f), 0f)
        assertTrue(appearance(query, listOf(same, close), MatchAggregation.SOFT_MAX, 1e-4).isFinite())
    }
}
