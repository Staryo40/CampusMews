package com.staryo.catgo.model.capture

import com.staryo.catgo.model.cat.CatSummary
import com.staryo.catgo.model.common.Box
import kotlinx.serialization.Serializable

@Serializable
data class CatReveal(
    val box: Box, 
    val tier: RevealTier, 
    val cat: CatSummary,
)
