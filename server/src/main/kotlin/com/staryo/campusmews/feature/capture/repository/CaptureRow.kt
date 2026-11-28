package com.staryo.campusmews.feature.capture.repository

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class CaptureRow(
    val id: Uuid,
    val shooterId: Uuid,
    val imageKey: String,
    val takenAt: Instant,
    val location: GeoLocation,
)
