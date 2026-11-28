package com.staryo.campusmews.feature.admin.protocol.response

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class NewCat(
    val profileId: Uuid,
)
