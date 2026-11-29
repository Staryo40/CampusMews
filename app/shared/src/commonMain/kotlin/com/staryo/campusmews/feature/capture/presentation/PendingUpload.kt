package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.uuid.Uuid

data class PendingUpload(
    val photo: ByteArray,
    val location: GeoLocation,
    val uploadId: Uuid,
)
