package com.staryo.catgo.feature.capture.repository

import com.staryo.catgo.enums.DetectionIdentityState
import com.staryo.catgo.model.common.Box
import kotlin.uuid.Uuid

data class CaptureDetectionRow(
    val id: Uuid,
    val box: Box,
    val profileId: Uuid,
    val state: DetectionIdentityState,
    val isRevealed: Boolean,
)
