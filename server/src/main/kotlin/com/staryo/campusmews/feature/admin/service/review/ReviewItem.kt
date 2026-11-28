package com.staryo.campusmews.feature.admin.service.review

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.common.Box
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class ReviewItem(
    val detectionId: Uuid,
    val captureId: Uuid,
    val imageUrl: String,
    val box: Box,
    val state: DetectionIdentityState,
    val profileId: Uuid,
    val profileName: String,
    val bestScore: Double?,
    val suggestions: List<Suggestion>,
)
