package com.staryo.campusmews.feature.admin.repository

import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Embeddings
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.rule.match.rank.GalleryEntry
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.uuid.Uuid

class AdminRepository {
    fun unconfirmedDetections(embeddingVersion: String): List<ReviewDetectionRow> =
        Detections
            .innerJoin(Captures)
            .innerJoin(Embeddings)
            .selectAll()
            .where {
                (Detections.identityState neq DetectionIdentityState.CONFIRMED) and
                    (Embeddings.embeddingVersion eq embeddingVersion)
            }.map {
                ReviewDetectionRow(
                    detectionId = it[Detections.id],
                    captureId = it[Captures.id],
                    imageKey = it[Captures.imageKey],
                    location = GeoLocation(it[Captures.lat], it[Captures.lon]),
                    box = boxOf(it),
                    profileId = it[Detections.profileId],
                    state = it[Detections.identityState],
                    vector = it[Embeddings.vector],
                )
            }

    fun gallery(embeddingVersion: String): List<AdminGalleryRow> =
        Detections
            .innerJoin(Captures)
            .innerJoin(Embeddings)
            .selectAll()
            .where {
                (Detections.identityState neq DetectionIdentityState.SUSPECTED) and
                    (Embeddings.embeddingVersion eq embeddingVersion)
            }.map {
                AdminGalleryRow(
                    detectionId = it[Detections.id],
                    entry = GalleryEntry(it[Detections.profileId], it[Embeddings.vector], GeoLocation(it[Captures.lat], it[Captures.lon])),
                )
            }

    fun photos(): List<AdminPhotoRow> =
        Detections
            .innerJoin(Captures)
            .selectAll()
            .map {
                AdminPhotoRow(
                    profileId = it[Detections.profileId],
                    detectionId = it[Detections.id],
                    captureId = it[Captures.id],
                    imageKey = it[Captures.imageKey],
                    takenAt = it[Captures.takenAt],
                    location = GeoLocation(it[Captures.lat], it[Captures.lon]),
                    box = boxOf(it),
                    state = it[Detections.identityState],
                )
            }

    fun setState(
        detectionId: Uuid,
        state: DetectionIdentityState,
    ) {
        Detections.update({ Detections.id eq detectionId }) { it[identityState] = state }
    }

    fun setProfile(
        detectionId: Uuid,
        profileId: Uuid,
    ) {
        Detections.update({ Detections.id eq detectionId }) { it[Detections.profileId] = profileId }
    }

    fun moveAll(
        fromProfileId: Uuid,
        toProfileId: Uuid,
    ) {
        Detections.update({ Detections.profileId eq fromProfileId }) { it[profileId] = toProfileId }
    }

    fun confirmAllOf(profileId: Uuid) {
        Detections.update({ Detections.profileId eq profileId }) { it[identityState] = DetectionIdentityState.CONFIRMED }
    }

    fun rename(
        profileId: Uuid,
        name: String?,
    ) {
        CatProfiles.update({ CatProfiles.id eq profileId }) { it[CatProfiles.name] = name }
    }

    fun setCover(
        profileId: Uuid,
        captureId: Uuid?,
    ) {
        CatProfiles.update({ CatProfiles.id eq profileId }) { it[coverCaptureId] = captureId }
    }

    private fun boxOf(row: ResultRow) = Box(row[Detections.boxX1], row[Detections.boxY1], row[Detections.boxX2], row[Detections.boxY2])
}
