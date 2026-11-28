package com.staryo.campusmews.feature.cat.rule

import com.staryo.campusmews.feature.cat.CatFixtures.id
import com.staryo.campusmews.feature.cat.CatFixtures.profile
import kotlin.test.Test
import kotlin.test.assertEquals

class PlaceholderNumbersTest {
    @Test
    fun numbersFollowCreationOrderFromOne() {
        val numbers = placeholderNumbers(listOf(profile(3, 300), profile(1, 100), profile(2, 200)))
        assertEquals(mapOf(id(1) to 1, id(2) to 2, id(3) to 3), numbers)
    }

    @Test
    fun sameCreationTimeIsBrokenById() {
        val numbers = placeholderNumbers(listOf(profile(2, 100), profile(1, 100)))
        assertEquals(1, numbers.getValue(id(1)))
        assertEquals(2, numbers.getValue(id(2)))
    }
}
