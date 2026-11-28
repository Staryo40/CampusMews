package com.staryo.campusmews.feature.admin.service.profile

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.Serializable
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
data class AdminPhoto(
    val detectionId: Uuid,
    val captureId: Uuid,
    val imageUrl: String,
    val takenAt: Instant,
    val location: GeoLocation,
    val box: Box,
    val state: DetectionIdentityState,
)
