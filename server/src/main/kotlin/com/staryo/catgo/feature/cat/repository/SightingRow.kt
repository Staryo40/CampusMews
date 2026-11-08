package com.staryo.catgo.feature.cat.repository

import com.staryo.catgo.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class SightingRow(
    val profileId: Uuid,
    val captureId: Uuid,
    val imageKey: String,
    val takenAt: Instant,
    val location: GeoLocation,
)
