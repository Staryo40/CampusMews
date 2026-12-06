package com.staryo.campusmews.feature.capture.repository

import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Embeddings
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.rule.match.rank.GalleryEntry
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertReturning
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.uuid.Uuid

class CaptureRepository {
    fun imageKeys(): List<String> = Captures.select(Captures.imageKey).map { it[Captures.imageKey] }

    fun insertCapture(
        shooterId: Uuid,
        imageKey: String,
        location: GeoLocation,
        clientUploadId: Uuid? = null,
    ): Uuid =
        Captures
            .insertReturning(listOf(Captures.id)) {
                it[Captures.shooterId] = shooterId
                it[Captures.imageKey] = imageKey
                it[lat] = location.lat
                it[lon] = location.lon
                it[Captures.clientUploadId] = clientUploadId
            }.single()[Captures.id]

    fun captureIdForUpload(
        shooterId: Uuid,
        clientUploadId: Uuid,
    ): Uuid? =
        Captures
            .select(Captures.id)
            .where { (Captures.shooterId eq shooterId) and (Captures.clientUploadId eq clientUploadId) }
            .singleOrNull()
            ?.get(Captures.id)

    fun insertDetection(
        captureId: Uuid,
        box: Box,
        profileId: Uuid,
        state: DetectionIdentityState,
        isRevealed: Boolean,
    ): Uuid =
        Detections
            .insertReturning(listOf(Detections.id)) {
                it[Detections.captureId] = captureId
                it[boxX1] = box.x1
                it[boxY1] = box.y1
                it[boxX2] = box.x2
                it[boxY2] = box.y2
                it[Detections.profileId] = profileId
                it[identityState] = state
                it[Detections.isRevealed] = isRevealed
                it[revealedProfileId] = profileId
                it[revealedState] = state
            }.single()[Detections.id]

    fun insertEmbedding(
        detectionId: Uuid,
        embeddingVersion: String,
        vector: FloatArray,
    ) {
        Embeddings.insert {
            it[Embeddings.detectionId] = detectionId
            it[Embeddings.embeddingVersion] = embeddingVersion
            it[Embeddings.vector] = vector
        }
    }

    fun gallery(embeddingVersion: String): List<GalleryEntry> =
        Embeddings
            .innerJoin(Detections)
            .innerJoin(Captures)
            .select(Detections.profileId, Embeddings.vector, Captures.lat, Captures.lon)
            .where {
                (Embeddings.embeddingVersion eq embeddingVersion) and
                    (Detections.identityState neq DetectionIdentityState.SUSPECTED)
            }.map { GalleryEntry(it[Detections.profileId], it[Embeddings.vector], GeoLocation(it[Captures.lat], it[Captures.lon])) }

    fun capture(id: Uuid): CaptureRow? =
        Captures
            .selectAll()
            .where { Captures.id eq id }
            .singleOrNull()
            ?.let {
                CaptureRow(
                    id = it[Captures.id],
                    shooterId = it[Captures.shooterId],
                    imageKey = it[Captures.imageKey],
                    takenAt = it[Captures.takenAt],
                    location = GeoLocation(it[Captures.lat], it[Captures.lon]),
                )
            }

    fun detectionsOf(captureId: Uuid): List<CaptureDetectionRow> =
        Detections
            .selectAll()
            .where { Detections.captureId eq captureId }
            .map {
                CaptureDetectionRow(
                    id = it[Detections.id],
                    box = Box(it[Detections.boxX1], it[Detections.boxY1], it[Detections.boxX2], it[Detections.boxY2]),
                    profileId = it[Detections.profileId],
                    state = it[Detections.identityState],
                    isRevealed = it[Detections.isRevealed],
                    revealedProfileId = it[Detections.revealedProfileId],
                    revealedState = it[Detections.revealedState],
                    revealedName = it[Detections.revealedName],
                )
            }

    fun detectionOwner(detectionId: Uuid): DetectionOwnerRow? =
        Detections
            .select(Detections.captureId, Detections.profileId)
            .where { Detections.id eq detectionId }
            .singleOrNull()
            ?.let { DetectionOwnerRow(it[Detections.captureId], it[Detections.profileId]) }

    fun setRevealedName(
        detectionId: Uuid,
        name: String?,
    ) {
        Detections.update({ Detections.id eq detectionId }) { it[revealedName] = name }
    }

    fun deleteDetection(detectionId: Uuid) {
        Detections.deleteWhere { Detections.id eq detectionId }
    }

    fun detectionCount(captureId: Uuid): Long =
        Detections
            .selectAll()
            .where { Detections.captureId eq captureId }
            .count()

    fun captureIdsOf(shooterId: Uuid): List<Uuid> =
        Captures
            .select(Captures.id)
            .where { Captures.shooterId eq shooterId }
            .map { it[Captures.id] }

    fun deleteCapture(captureId: Uuid) {
        Captures.deleteWhere { Captures.id eq captureId }
    }
}
