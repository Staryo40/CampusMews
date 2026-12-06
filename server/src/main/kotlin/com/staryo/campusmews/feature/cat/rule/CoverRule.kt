package com.staryo.campusmews.feature.cat.rule

import com.staryo.campusmews.feature.cat.repository.SightingRow
import kotlin.uuid.Uuid

fun chooseCover(
    chosenCover: Uuid?,
    sightings: List<SightingRow>,
    detectionCounts: Map<Uuid, Int>,
): Uuid? {
    if (chosenCover != null && sightings.any { it.captureId == chosenCover }) return chosenCover

    return sightings
        .minWithOrNull(
            compareBy<SightingRow> { detectionCounts[it.captureId] ?: 0 }
                .thenBy { it.takenAt },
        )?.captureId
}
