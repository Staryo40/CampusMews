package com.staryo.catgo.feature.admin.repository

import com.staryo.catgo.enums.DetectionIdentityState
import com.staryo.catgo.model.common.Box
import com.staryo.catgo.model.common.GeoLocation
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
