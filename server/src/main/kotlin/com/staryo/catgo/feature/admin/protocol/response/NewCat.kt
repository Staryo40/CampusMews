package com.staryo.catgo.feature.admin.protocol.response

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class NewCat(
    val profileId: Uuid,
)
