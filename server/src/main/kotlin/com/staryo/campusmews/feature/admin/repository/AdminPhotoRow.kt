package com.staryo.campusmews.feature.admin.repository

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class AdminPhotoRow(
    val profileId: Uuid,
    val detectionId: Uuid,
    val captureId: Uuid,
    val imageKey: String,
    val takenAt: Instant,
    val location: GeoLocation,
    val box: Box,
    val state: DetectionIdentityState,
)
