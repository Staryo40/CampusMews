package com.staryo.campusmews.feature.collection.repository

import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.Detections
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import kotlin.uuid.Uuid

class CollectionRepository {
    fun detectionsOf(viewer: Uuid): List<ViewerDetectionRow> =
        Detections.innerJoin(Captures)
            .select(Detections.captureId, Detections.profileId, Detections.identityState, Detections.isRevealed, Captures.takenAt)
            .where { Captures.shooterId eq viewer }
            .map {
                ViewerDetectionRow(
                    captureId = it[Detections.captureId],
                    profileId = it[Detections.profileId],
                    state = it[Detections.identityState],
                    isRevealed = it[Detections.isRevealed],
                    takenAt = it[Captures.takenAt],
                )
            }

    fun capturesOf(viewer: Uuid): List<ViewerCaptureRow> =
        Captures.selectAll()
            .where { Captures.shooterId eq viewer }
            .orderBy(Captures.takenAt to SortOrder.DESC)
            .map { ViewerCaptureRow(it[Captures.id], it[Captures.imageKey], it[Captures.takenAt]) }

    fun captureCount(viewer: Uuid): Long =
        Captures.selectAll().where { Captures.shooterId eq viewer }.count()
}
