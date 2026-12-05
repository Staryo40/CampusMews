package com.staryo.campusmews.feature.seed.rule

import kotlinx.serialization.Serializable

@Serializable
data class SeedCatalog(
    val cats: List<SeedCat>,
    val photos: List<SeedPhoto>,
)
