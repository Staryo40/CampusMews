package com.staryo.catgo.feature.admin.protocol.request

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class MergeProfile(
    val intoProfileId: Uuid,
)
