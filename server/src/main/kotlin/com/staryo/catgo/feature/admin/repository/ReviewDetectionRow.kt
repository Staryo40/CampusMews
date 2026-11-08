package com.staryo.catgo.feature.admin.repository

import com.staryo.catgo.enums.DetectionIdentityState
import com.staryo.catgo.model.common.Box
import com.staryo.catgo.model.common.GeoLocation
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
