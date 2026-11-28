package com.staryo.campusmews.feature.admin.repository

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import kotlin.uuid.Uuid

data class ReviewDetectionRow(
    val detectionId: Uuid,
    val captureId: Uuid,
    val imageKey: String,
    val location: GeoLocation,
    val box: Box,
    val profileId: Uuid,
    val state: DetectionIdentityState,
    val vector: FloatArray,
)
