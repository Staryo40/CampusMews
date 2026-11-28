package com.staryo.campusmews.feature.admin.protocol.request

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class MoveDetection(
    val profileId: Uuid,
)
