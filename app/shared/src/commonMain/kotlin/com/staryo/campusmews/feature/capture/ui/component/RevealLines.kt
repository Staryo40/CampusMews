package com.staryo.campusmews.feature.capture.ui.component

import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.RevealTier

fun revealLinesOf(summary: CaptureSummary): List<String> {
    val count = 1 + summary.others.size
    val main = revealLineOf(summary.main)

    return if (count > 1) listOf("You captured $count cats", main) else listOf(main)
}

fun revealLineOf(reveal: CatReveal): String = when (reveal.tier) {
    RevealTier.MATCHED -> "it's ${reveal.cat.displayName}!"
    RevealTier.SUSPECTED -> "looks like ${reveal.cat.displayName}?"
    RevealTier.NEW -> "new cat!"
}
