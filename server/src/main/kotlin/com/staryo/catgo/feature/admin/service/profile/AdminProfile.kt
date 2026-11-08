package com.staryo.catgo.feature.admin.service.profile

import kotlin.uuid.Uuid

data class AdminProfile(
    val id: Uuid,
    val name: String?,
    val displayName: String,
    val chosenCoverCaptureId: Uuid?,
    val photos: List<AdminPhoto>,
)
