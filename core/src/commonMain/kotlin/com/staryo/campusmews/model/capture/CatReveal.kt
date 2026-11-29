package com.staryo.campusmews.model.capture

import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.common.Box
import kotlin.time.Instant
import kotlinx.serialization.Serializable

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
