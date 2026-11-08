package com.staryo.catgo.feature.admin.service.curation

import com.staryo.catgo.feature.cat.repository.CatRepository
import com.staryo.catgo.feature.capture.repository.CaptureRepository
import com.staryo.catgo.storage.ImageStore
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

class RemovalService(
    private val database: Database, 
    private val captureRepository: CaptureRepository,
    private val catRepository: CatRepository, 
    private val imageStore: ImageStore,
) {
    fun removeDetection(detectionId: Uuid): Boolean {
        var removedImageKey: String? = null
        val found = transaction(database) {
            val owner = captureRepository.detectionOwner(detectionId) ?: return@transaction false
            
            captureRepository.deleteDetection(detectionId)
            removedImageKey = cleanUpCapture(owner.captureId)
            cleanUpProfile(owner.profileId)
            true
        }
        removedImageKey?.let { imageStore.delete(it) }
        
        return found
    }

    fun cleanUpProfile(profileId: Uuid): Boolean {
        if (catRepository.detectionCount(profileId) > 0) return false
        
        catRepository.deleteProfile(profileId)
        return true
    }

    private fun cleanUpCapture(captureId: Uuid): String? {
        if (captureRepository.detectionCount(captureId) > 0) return null
        val imageKey = captureRepository.capture(captureId)?.imageKey
        
        captureRepository.deleteCapture(captureId)
        return imageKey
    }
}
