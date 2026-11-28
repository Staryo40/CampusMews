package com.staryo.campusmews.rule.detection

import com.staryo.campusmews.rule.detection.DetectionFixtures.BEAR
import com.staryo.campusmews.rule.detection.DetectionFixtures.BIRD
import com.staryo.campusmews.rule.detection.DetectionFixtures.DOG
import com.staryo.campusmews.rule.detection.DetectionFixtures.detection
import com.staryo.campusmews.rule.detection.DetectionFixtures.settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AcceptRuleTest {
    @Test
    fun keepsOnlyCatsWhenAnyCatPresent() {
        val cat = detection(0.1f, 0.1f, 0.4f, 0.4f, score = 0.9f)
        val dog = detection(0.5f, 0.5f, 0.9f, 0.9f, classId = DOG, score = 0.95f)
        assertEquals(listOf(cat), acceptDetections(listOf(cat, dog), settings))
    }

    @Test
    fun dropsBelowDetectConf() {
        val strong = detection(0.1f, 0.1f, 0.4f, 0.4f, score = 0.9f)
        val weak = detection(0.5f, 0.5f, 0.9f, 0.9f, score = 0.2f)
        assertEquals(listOf(strong), acceptDetections(listOf(strong, weak), settings))
    }

    @Test
    fun rescuesBestRescueBoxWhenNoCat() {
        val dog = detection(0.1f, 0.1f, 0.4f, 0.4f, classId = DOG, score = 0.6f)
        val bear = detection(0.5f, 0.5f, 0.9f, 0.9f, classId = BEAR, score = 0.8f)
        assertEquals(listOf(bear), acceptDetections(listOf(dog, bear), settings))
    }

    @Test
    fun birdIsNeverRescued() {
        val bird = detection(0.1f, 0.1f, 0.4f, 0.4f, classId = BIRD, score = 0.9f)
        assertTrue(acceptDetections(listOf(bird), settings).isEmpty())
    }

    @Test
    fun emptyWhenNothingConfident() {
        val cat = detection(0.1f, 0.1f, 0.4f, 0.4f, score = 0.1f)
        val dog = detection(0.5f, 0.5f, 0.9f, 0.9f, classId = DOG, score = 0.1f)
        assertTrue(acceptDetections(listOf(cat, dog), settings).isEmpty())
    }
}
