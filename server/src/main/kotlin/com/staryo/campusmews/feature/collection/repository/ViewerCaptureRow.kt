package com.staryo.campusmews.feature.collection.repository

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class ViewerCaptureRow(
    val id: Uuid,
    val imageKey: String,
    val takenAt: Instant,
    val location: GeoLocation,
)
