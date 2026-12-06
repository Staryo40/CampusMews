package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.RevealTier

// the pill under the reveal's title: how this cat sits in your journal
sealed interface RevealPill {
    data class NewCat(
        val name: String,
    ) : RevealPill

    data object FirstMeeting : RevealPill

    data object MetAgainToday : RevealPill

    data class MetBefore(
        val days: Int,
    ) : RevealPill

    val isNew: Boolean get() = this is NewCat || this == FirstMeeting
}

fun revealPillOf(reveal: CatReveal): RevealPill =
    when {
        reveal.tier == RevealTier.NEW -> RevealPill.NewCat(reveal.cat.displayName)
        reveal.metAgainToday -> RevealPill.MetAgainToday
        reveal.timesMet <= 1 -> RevealPill.FirstMeeting
        else -> RevealPill.MetBefore(reveal.timesMet)
    }

fun ordinalOf(n: Int): String {
    val suffix =
        when {
            n % 100 in 11..13 -> "th"
            n % 10 == 1 -> "st"
            n % 10 == 2 -> "nd"
            n % 10 == 3 -> "rd"
            else -> "th"
        }

    return "$n$suffix"
}
