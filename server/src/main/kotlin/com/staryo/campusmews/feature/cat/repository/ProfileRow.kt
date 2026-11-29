package com.staryo.campusmews.feature.cat.repository

import kotlin.time.Instant
import kotlin.uuid.Uuid

data class ProfileRow(
    val id: Uuid,
    val name: String?,
    val coverCaptureId: Uuid?,
    val createdAt: Instant,
    val number: Int,
)
