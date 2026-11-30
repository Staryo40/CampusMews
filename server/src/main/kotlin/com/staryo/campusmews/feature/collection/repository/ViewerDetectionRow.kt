package com.staryo.campusmews.feature.collection.repository

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.common.Box
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class ViewerDetectionRow(
    val captureId: Uuid,
    val profileId: Uuid,
    val state: DetectionIdentityState,
    val isRevealed: Boolean,
    val takenAt: Instant,
    val revealedProfileId: Uuid?,
    val revealedName: String?,
    val revealedState: DetectionIdentityState,
    val box: Box,
)
