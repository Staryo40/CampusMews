package com.staryo.campusmews.feature.admin.service.profile

import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class AdminProfile(
    val id: Uuid,
    val name: String?,
    val displayName: String,
    val chosenCoverCaptureId: Uuid?,
    val photos: List<AdminPhoto>,
)
