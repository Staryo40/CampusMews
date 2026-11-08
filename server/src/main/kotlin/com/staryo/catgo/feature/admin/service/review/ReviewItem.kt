package com.staryo.catgo.feature.admin.service.review

import com.staryo.catgo.enums.DetectionIdentityState
import com.staryo.catgo.model.common.Box
import kotlin.uuid.Uuid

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
