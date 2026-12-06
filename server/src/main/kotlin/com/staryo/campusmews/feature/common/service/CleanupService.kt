package com.staryo.campusmews.feature.common.service

import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.cat.repository.CatRepository
import kotlin.uuid.Uuid

// Runs inside the caller's transaction; the caller deletes any returned image after it commits
class CleanupService(
    private val captureRepository: CaptureRepository,
    private val catRepository: CatRepository,
) {
    fun cleanUpProfile(profileId: Uuid): Boolean {
        if (catRepository.detectionCount(profileId) > 0) return false

        catRepository.deleteProfile(profileId)
        return true
    }

    fun deleteCapture(captureId: Uuid): String? {
        val capture = captureRepository.capture(captureId) ?: return null
        val profileIds = captureRepository.detectionsOf(captureId).map { it.profileId }.toSet()

        captureRepository.deleteCapture(captureId)
        for (profileId in profileIds) {
            cleanUpProfile(profileId)
        }
        return capture.imageKey
    }

    fun cleanUpCapture(captureId: Uuid): String? {
        if (captureRepository.detectionCount(captureId) > 0) return null
        val imageKey = captureRepository.capture(captureId)?.imageKey

        captureRepository.deleteCapture(captureId)
        return imageKey
    }
}
