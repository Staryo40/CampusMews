package com.staryo.campusmews.feature.capture.ui.component

import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.RevealTier

fun revealLineOf(reveal: CatReveal): String = when (reveal.tier) {
    RevealTier.MATCHED -> "it's ${reveal.cat.displayName}!"
    RevealTier.SUSPECTED -> "looks like ${reveal.cat.displayName}?"
    RevealTier.NEW -> "new cat!"
}
