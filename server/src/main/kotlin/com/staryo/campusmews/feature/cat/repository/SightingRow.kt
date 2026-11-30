package com.staryo.campusmews.feature.cat.repository

import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class SightingRow(
    val profileId: Uuid,
    val captureId: Uuid,
    val imageKey: String,
    // this cat's box in the photo
    val box: Box,
    val takenAt: Instant,
    val location: GeoLocation,
    val takerId: Uuid,
    val takerName: String?,
    val takerAvatarKey: String?,
    // matched or confirmed, so anyone may see it; false for your own revealed wild cat
    val public: Boolean = true,
)
