package com.staryo.campusmews.feature.admin.service.curation

import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.deletePhoto
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

class RemovalService(
    private val database: Database,
    private val captureRepository: CaptureRepository,
    private val cleanupService: CleanupService,
    private val imageStore: ImageStore,
) {
    fun removeDetection(detectionId: Uuid): Boolean {
        var removedImageKey: String? = null
        val found =
            transaction(database) {
                val owner = captureRepository.detectionOwner(detectionId) ?: return@transaction false

                captureRepository.deleteDetection(detectionId)
                removedImageKey = cleanupService.cleanUpCapture(owner.captureId)
                cleanupService.cleanUpProfile(owner.profileId)
                true
            }
        removedImageKey?.let { imageStore.deletePhoto(it) }

        return found
    }
}
