package com.staryo.campusmews.feature.cat.repository

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class SightingRow(
    val profileId: Uuid,
    val captureId: Uuid,
    val imageKey: String,
    val takenAt: Instant,
    val location: GeoLocation,
    val takerId: Uuid,
    val takerName: String?,
    val takerAvatarKey: String?,
)
