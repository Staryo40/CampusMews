package com.staryo.campusmews.feature.sample.repository

import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import com.staryo.campusmews.db.table.Detections
import com.staryo.campusmews.db.table.Users
import com.staryo.campusmews.enums.DetectionIdentityState
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.time.Instant
import kotlin.uuid.Uuid

class SampleRepository {
    fun setJoinedAt(
        userId: Uuid,
        at: Instant,
    ) {
        Users.update({ Users.id eq userId }) { it[createdAt] = at }
    }

    fun setTakenAt(
        captureId: Uuid,
        at: Instant,
    ) {
        Captures.update({ Captures.id eq captureId }) { it[takenAt] = at }
    }

    fun setFirstGuess(
        detectionId: Uuid,
        profileId: Uuid,
        state: DetectionIdentityState,
    ) {
        Detections.update({ Detections.id eq detectionId }) {
            it[revealedProfileId] = profileId
            it[revealedState] = state
        }
    }

    fun nameCat(
        profileId: Uuid,
        name: String,
    ) {
        CatProfiles.update({ CatProfiles.id eq profileId }) { it[CatProfiles.name] = name }
    }
}
