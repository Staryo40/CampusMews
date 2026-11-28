package com.staryo.campusmews.feature.admin.repository

import com.staryo.campusmews.feature.capture.rule.match.rank.GalleryEntry
import kotlin.uuid.Uuid

data class AdminGalleryRow(
    val detectionId: Uuid,
    val entry: GalleryEntry,
)
