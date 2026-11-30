package com.staryo.campusmews.feature.capture.presentation

import kotlin.uuid.Uuid

// the last photo sent this session, kept for the thumbnail by the shutter
class LastShot(
    val photo: ByteArray,
    val captureId: Uuid,
)
