package com.staryo.campusmews.feature.seed.repository

import com.staryo.campusmews.db.table.Captures
import com.staryo.campusmews.db.table.CatProfiles
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.update
import kotlin.time.Instant
import kotlin.uuid.Uuid

class SeedRepository {
    fun setTakenAt(
        captureId: Uuid,
        at: Instant,
    ) {
        Captures.update({ Captures.id eq captureId }) { it[takenAt] = at }
    }

    fun nameCat(
        profileId: Uuid,
        name: String,
    ) {
        CatProfiles.update({ CatProfiles.id eq profileId }) { it[CatProfiles.name] = name }
    }

    fun setCover(
        profileId: Uuid,
        captureId: Uuid,
    ) {
        CatProfiles.update({ CatProfiles.id eq profileId }) { it[coverCaptureId] = captureId }
    }
}
