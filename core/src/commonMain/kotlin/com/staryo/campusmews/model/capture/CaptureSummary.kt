package com.staryo.campusmews.model.capture

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class CaptureSummary(
    val captureId: Uuid,
    val imageUrl: String,
    val takenAt: Instant,
    val location: GeoLocation,
    val locationName: String,
    val main: CatReveal,
    val others: List<CatReveal>,
)
