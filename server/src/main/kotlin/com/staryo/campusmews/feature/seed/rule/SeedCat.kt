package com.staryo.campusmews.feature.seed.rule

import kotlinx.serialization.Serializable

// key is the cat's id in CatProfiler; cover is a photo path, or null to pick the clearest one
@Serializable
data class SeedCat(
    val key: Int,
    val name: String? = null,
    val cover: String? = null,
)
