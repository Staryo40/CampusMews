package com.staryo.campusmews.feature.seed.service

import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.thumbKeyOf
import com.staryo.campusmews.storage.thumbnailOf
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

private const val PROGRESS_EVERY = 100

data class BackfillResult(
    val made: Int,
    val existing: Int,
    val missing: List<String>,
)

class ThumbBackfillService(
    private val database: Database,
    private val captureRepository: CaptureRepository,
    private val imageStore: ImageStore,
) {
    fun backfill(log: (String) -> Unit = {}): BackfillResult {
        val keys = transaction(database) { captureRepository.imageKeys() }
        var made = 0
        var existing = 0
        val missing = mutableListOf<String>()

        for ((index, key) in keys.withIndex()) {
            val thumbKey = thumbKeyOf(key)
            if (imageStore.load(thumbKey) != null) {
                existing++
            } else {
                val original = imageStore.load(key)
                if (original == null) {
                    missing += key
                } else {
                    imageStore.save(thumbKey, thumbnailOf(loadUprightImage(original)))
                    made++
                }
            }
            if ((index + 1) % PROGRESS_EVERY == 0) log("${index + 1} / ${keys.size} photos, $made made")
        }

        return BackfillResult(made, existing, missing)
    }
}
