package com.staryo.campusmews.feature.seed.service

import kotlin.uuid.Uuid

sealed interface SeedResult {
    data object NeedsModel : SeedResult

    data object AlreadySeeded : SeedResult

    data class Seeded(
        val cats: Int,
        val photos: Int,
        val skipped: List<SkippedPhoto>,
        val userId: Uuid,
    ) : SeedResult
}

data class SkippedPhoto(
    val path: String,
    val reason: String,
)
