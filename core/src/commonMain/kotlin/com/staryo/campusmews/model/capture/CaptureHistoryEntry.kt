package com.staryo.campusmews.model.capture

import com.staryo.campusmews.model.common.Box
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
    // how sure the app is about the main cat now
    val mainTier: RevealTier,
    // the main cat in the photo, in its pixels
    val mainBox: Box,
    val locationName: String,
    val catIds: List<Uuid>,
    // what the reveal first said, when an admin correction has changed it since
    val firstGuess: FirstGuess?,
)
