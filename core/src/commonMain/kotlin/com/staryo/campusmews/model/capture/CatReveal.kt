package com.staryo.campusmews.model.capture

import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.common.Box
import kotlinx.serialization.Serializable

@Serializable
data class CatReveal(
    val box: Box, 
    val tier: RevealTier, 
    val cat: CatSummary,
)
