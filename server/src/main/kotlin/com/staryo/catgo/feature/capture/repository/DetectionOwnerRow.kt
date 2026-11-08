package com.staryo.catgo.feature.capture.repository

import kotlin.uuid.Uuid

data class DetectionOwnerRow(
    val captureId: Uuid,
    val profileId: Uuid,
)
