package com.staryo.campusmews.model.cat

import kotlinx.serialization.Serializable

@Serializable
data class CatDetail(
    val cat: CatSummary, 
    val photos: List<CatPhoto>,
)
