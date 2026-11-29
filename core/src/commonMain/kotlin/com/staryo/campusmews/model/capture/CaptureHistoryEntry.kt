package com.staryo.campusmews.model.capture

import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CaptureHistoryEntry(
    val captureId: Uuid,
    val takenAt: Instant,
    val thumbnailUrl: String,
    val catCount: Int,
    val mainCatName: String,
    val locationName: String,
    val catIds: List<Uuid>,
    val firstGuessName: String?,
)
