package com.staryo.campusmews.model.capture

import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.common.Box
import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class CatReveal(
    val box: Box,
    val tier: RevealTier,
    val cat: CatSummary,
    val timesMet: Int,
    val metAgainToday: Boolean,
    val firstMetAt: Instant,
    val firstGuess: FirstGuess?,
)
