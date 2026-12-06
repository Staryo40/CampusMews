package com.staryo.campusmews.feature.admin

import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.model.common.Box
import com.staryo.campusmews.model.common.GeoLocation
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.math.sqrt
import kotlin.uuid.Uuid

internal class AdminRows(
    private val database: Database,
) {
    private val rows = TestRows(database)
    private val captures = CaptureRepository()
    private val shooter = rows.user("shooter")

    data class Photo(
        val detectionId: Uuid,
        val captureId: Uuid,
    )

    fun profile(name: String? = null): Uuid = rows.profile(name)

    fun vector(cosine: Float) = floatArrayOf(cosine, sqrt(1 - cosine * cosine), 0f)

    fun photo(
        profile: Uuid,
        state: DetectionIdentityState = DetectionIdentityState.MATCHED,
        vector: FloatArray = vector(1f),
        captureId: Uuid? = null,
    ): Photo =
        transaction(database) {
            val capture = captureId ?: captures.insertCapture(shooter, "captures/${Uuid.random()}.jpg", GeoLocation(-6.8915, 107.6107))
            val detection = captures.insertDetection(capture, Box(0, 0, 10, 10), profile, state, isRevealed = true)
            captures.insertEmbedding(detection, "test", vector)
            Photo(detection, capture)
        }
}
