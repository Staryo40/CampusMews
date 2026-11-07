package com.staryo.catgo.model.cat

import kotlinx.serialization.Serializable

@Serializable
data class CatDetail(
    val cat: CatSummary, 
    val photos: List<CatPhoto>,
)
