package com.staryo.catgo.feature.admin.protocol.request

import kotlinx.serialization.Serializable

@Serializable
data class RenameProfile(
    val name: String?,
)
