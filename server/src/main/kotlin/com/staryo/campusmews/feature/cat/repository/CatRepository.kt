package com.staryo.campusmews.feature.cat.repository

import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Users
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.count
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertReturning
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import kotlin.uuid.Uuid

private val PUBLIC_STATES = listOf(DetectionIdentityState.MATCHED, DetectionIdentityState.CONFIRMED)

class CatRepository {
    fun createProfile(): Uuid =
        CatProfiles
            .insertReturning(listOf(CatProfiles.id)) { it[name] = null }
            .single()[CatProfiles.id]

    fun profiles(): List<ProfileRow> =
        CatProfiles
            .selectAll()
            .orderBy(CatProfiles.createdAt to SortOrder.ASC)
            .map { toProfileRow(it) }

    fun profile(id: Uuid): ProfileRow? =
        CatProfiles
            .selectAll()
            .where { CatProfiles.id eq id }
            .singleOrNull()
            ?.let { toProfileRow(it) }

    fun publicSightings(): List<SightingRow> =
        sightingQuery()
            .where { Detections.identityState inList PUBLIC_STATES }
            .map { toSightingRow(it) }

    fun publicSightingsOf(profileId: Uuid): List<SightingRow> =
        sightingQuery()
            .where { (Detections.identityState inList PUBLIC_STATES) and (Detections.profileId eq profileId) }
            .map { toSightingRow(it) }

    fun revealedWildSightingsOf(viewer: Uuid): List<SightingRow> =
        sightingQuery()
            .where {
                (Detections.identityState eq DetectionIdentityState.WILD) and
                    (Detections.isRevealed eq true) and
                    (Captures.shooterId eq viewer)
            }.map { toSightingRow(it) }

    fun detectionCounts(captureIds: Collection<Uuid>): Map<Uuid, Int> {
        val count = Detections.id.count()

        return Detections
            .select(Detections.captureId, count)
            .where { Detections.captureId inList captureIds }
            .groupBy(Detections.captureId)
            .associate { it[Detections.captureId] to it[count].toInt() }
    }

    fun detectionCount(profileId: Uuid): Long =
        Detections
            .selectAll()
            .where { Detections.profileId eq profileId }
            .count()

    fun deleteProfile(profileId: Uuid) {
        CatProfiles.deleteWhere { CatProfiles.id eq profileId }
    }

    private fun sightingQuery() =
        Detections.innerJoin(Captures).innerJoin(Users).select(
            Detections.profileId,
            Detections.boxX1,
            Detections.boxY1,
            Detections.boxX2,
            Detections.boxY2,
            Detections.identityState,
            Captures.id,
            Captures.imageKey,
            Captures.takenAt,
            Captures.lat,
            Captures.lon,
            Users.id,
            Users.username,
            Users.avatarKey,
        )

    private fun toProfileRow(row: ResultRow) =
        ProfileRow(
            id = row[CatProfiles.id],
            name = row[CatProfiles.name],
            coverCaptureId = row[CatProfiles.coverCaptureId],
            createdAt = row[CatProfiles.createdAt],
            number = row[CatProfiles.number],
        )

    private fun toSightingRow(row: ResultRow) =
        SightingRow(
            profileId = row[Detections.profileId],
            captureId = row[Captures.id],
            imageKey = row[Captures.imageKey],
            box = Box(row[Detections.boxX1], row[Detections.boxY1], row[Detections.boxX2], row[Detections.boxY2]),
            takenAt = row[Captures.takenAt],
            location = GeoLocation(row[Captures.lat], row[Captures.lon]),
            takerId = row[Users.id],
            takerName = row[Users.username],
            takerAvatarKey = row[Users.avatarKey],
            public = row[Detections.identityState] in PUBLIC_STATES,
        )
}
