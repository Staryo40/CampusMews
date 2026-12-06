package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import kotlin.uuid.Uuid

fun catsLeavingJournal(
    captureId: Uuid,
    history: List<CaptureHistoryEntry>,
): List<Uuid> {
    val photo = history.firstOrNull { it.captureId == captureId } ?: return emptyList()
    val inOtherPhotos = history.filter { it.captureId != captureId }.flatMap { it.catIds }.toSet()

    return photo.catIds.filter { it !in inOtherPhotos }
}
