package com.staryo.campusmews.rule.detection

import com.staryo.campusmews.rule.detection.DetectionFixtures.detection
import com.staryo.campusmews.rule.detection.DetectionFixtures.settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CountRuleTest {
    @Test
    fun singleBoxCounts() {
        val cat = detection(0.1f, 0.1f, 0.5f, 0.5f)
        assertEquals(listOf(cat), countDetections(listOf(cat), settings))
    }

    @Test
    fun separateBoxesBothCount() {
        val a = detection(0.1f, 0.1f, 0.4f, 0.4f, score = 0.9f)
        val b = detection(0.6f, 0.6f, 0.9f, 0.9f, score = 0.8f)
        assertEquals(listOf(a, b), countDetections(listOf(a, b), settings))
    }

    @Test
    fun headInsideBodyIsUncounted() {
        val body = detection(0.1f, 0.1f, 0.6f, 0.6f, score = 0.9f)
        val head = detection(0.2f, 0.2f, 0.3f, 0.3f, score = 0.85f)
        assertEquals(listOf(body), countDetections(listOf(body, head), settings))
    }

    @Test
    fun boxCoveringTwoCatsIsUncountedButCatsStay() {
        val group = detection(0.0f, 0.0f, 1.0f, 1.0f, score = 0.9f)
        val catA = detection(0.1f, 0.1f, 0.4f, 0.4f, score = 0.8f)
        val catB = detection(0.6f, 0.6f, 0.9f, 0.9f, score = 0.7f)
        assertEquals(listOf(catA, catB), countDetections(listOf(group, catA, catB), settings))
    }

    @Test
    fun weakSideBoxDroppedByRelativeConfidence() {
        val strong = detection(0.1f, 0.1f, 0.4f, 0.4f, score = 0.9f)
        val weak = detection(0.6f, 0.6f, 0.9f, 0.9f, score = 0.3f)
        assertEquals(listOf(strong), countDetections(listOf(strong, weak), settings))
    }

    @Test
    fun bestBoxAlwaysStays() {
        val onlyWeak = detection(0.1f, 0.1f, 0.4f, 0.4f, score = 0.3f)
        assertEquals(listOf(onlyWeak), countDetections(listOf(onlyWeak), settings))
        assertTrue(countDetections(emptyList(), settings).isEmpty())
    }
}
