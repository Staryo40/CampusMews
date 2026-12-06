package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.feature.capture.mainReveal
import com.staryo.campusmews.feature.capture.newReveal
import kotlin.test.Test
import kotlin.test.assertEquals

class RevealPillTest {
    @Test
    fun newCatCarriesItsPlaceholderName() {
        assertEquals(RevealPill.NewCat(newReveal.cat.displayName), revealPillOf(newReveal))
    }

    @Test
    fun firstDayWithAKnownCatIsNewToYourJournal() {
        assertEquals(RevealPill.FirstMeeting, revealPillOf(mainReveal.copy(timesMet = 1, metAgainToday = false)))
    }

    @Test
    fun anotherPhotoTheSameDayIsMetAgainToday() {
        assertEquals(RevealPill.MetAgainToday, revealPillOf(mainReveal.copy(timesMet = 1, metAgainToday = true)))
    }

    @Test
    fun anotherDayCountsTheDays() {
        assertEquals(RevealPill.MetBefore(4), revealPillOf(mainReveal.copy(timesMet = 4, metAgainToday = false)))
    }

    @Test
    fun ordinalsFollowEnglish() {
        assertEquals(
            listOf("1st", "2nd", "3rd", "4th", "11th", "12th", "13th", "21st", "22nd", "102nd"),
            listOf(1, 2, 3, 4, 11, 12, 13, 21, 22, 102).map(::ordinalOf),
        )
    }
}
