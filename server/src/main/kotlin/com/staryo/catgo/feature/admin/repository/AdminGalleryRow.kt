package com.staryo.catgo.feature.admin.repository

import com.staryo.catgo.feature.capture.rule.match.rank.GalleryEntry
import kotlin.uuid.Uuid

data class AdminGalleryRow(
    val detectionId: Uuid,
    val entry: GalleryEntry,
)
