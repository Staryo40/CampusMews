package com.staryo.campusmews.feature.collection.repository

import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Users
import com.staryo.campusmews.feature.collection.rule.isCollected
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CollectionRepository {
    fun detectionsOf(viewer: Uuid): List<ViewerDetectionRow> =
        Detections
            .innerJoin(Captures)
            .select(
                Detections.captureId,
                Detections.profileId,
                Detections.identityState,
                Detections.isRevealed,
                Captures.takenAt,
                Detections.revealedProfileId,
                Detections.revealedName,
                Detections.revealedState,
                Detections.boxX1,
                Detections.boxY1,
                Detections.boxX2,
                Detections.boxY2,
            ).where { Captures.shooterId eq viewer }
            .map {
                ViewerDetectionRow(
                    captureId = it[Detections.captureId],
                    profileId = it[Detections.profileId],
                    state = it[Detections.identityState],
                    isRevealed = it[Detections.isRevealed],
                    takenAt = it[Captures.takenAt],
                    revealedProfileId = it[Detections.revealedProfileId],
                    revealedName = it[Detections.revealedName],
                    revealedState = it[Detections.revealedState],
                    box = Box(it[Detections.boxX1], it[Detections.boxY1], it[Detections.boxX2], it[Detections.boxY2]),
                )
            }

    fun capturesOf(viewer: Uuid): List<ViewerCaptureRow> =
        Captures
            .selectAll()
            .where { Captures.shooterId eq viewer }
            .orderBy(Captures.takenAt to SortOrder.DESC)
            .map {
                ViewerCaptureRow(
                    it[Captures.id],
                    it[Captures.imageKey],
                    it[Captures.takenAt],
                    GeoLocation(it[Captures.lat], it[Captures.lon]),
                )
            }

    fun collectorCounts(profileIds: Set<Uuid>): Map<Uuid, Int> =
        Detections
            .innerJoin(Captures)
            .select(Detections.profileId, Captures.shooterId, Detections.identityState, Detections.isRevealed)
            .where { Detections.profileId inList profileIds }
            .filter { isCollected(it[Detections.identityState], it[Detections.isRevealed]) }
            .groupBy({ it[Detections.profileId] }, { it[Captures.shooterId] })
            .mapValues { (_, shooters) -> shooters.toSet().size }

    fun joinedAt(viewer: Uuid): Instant? =
        Users
            .select(Users.createdAt)
            .where { Users.id eq viewer }
            .singleOrNull()
            ?.get(Users.createdAt)
}
