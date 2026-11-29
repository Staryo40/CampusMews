package com.staryo.campusmews.feature.capture.repository

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.common.Box
import kotlin.uuid.Uuid

data class CaptureDetectionRow(
    val id: Uuid,
    val box: Box,
    val profileId: Uuid,
    val state: DetectionIdentityState,
    val isRevealed: Boolean,
    val revealedProfileId: Uuid?,
    val revealedState: DetectionIdentityState,
    val revealedName: String?,
)
