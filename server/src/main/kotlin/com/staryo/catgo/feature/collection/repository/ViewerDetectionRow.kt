package com.staryo.catgo.feature.collection.repository

import com.staryo.catgo.enums.DetectionIdentityState
import kotlin.uuid.Uuid

data class ViewerDetectionRow(
    val captureId: Uuid,
    val profileId: Uuid,
    val state: DetectionIdentityState,
    val isRevealed: Boolean,
)
