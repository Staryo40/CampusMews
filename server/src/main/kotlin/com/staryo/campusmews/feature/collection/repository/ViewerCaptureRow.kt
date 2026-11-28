package com.staryo.campusmews.feature.collection.repository

import kotlin.time.Instant
import kotlin.uuid.Uuid

data class ViewerCaptureRow(
    val id: Uuid,
    val imageKey: String,
    val takenAt: Instant,
)
