package com.staryo.campusmews.feature.admin.service.curation

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.admin.repository.AdminRepository
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.common.service.CleanupService
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

class CurationService(
    private val database: Database,
    private val adminRepository: AdminRepository,
    private val captureRepository: CaptureRepository,
    private val catRepository: CatRepository,
    private val cleanupService: CleanupService,
) {
    fun confirm(detectionId: Uuid): Boolean =
        transaction(database) {
            if (captureRepository.detectionOwner(detectionId) == null) return@transaction false
            adminRepository.setState(detectionId, DetectionIdentityState.CONFIRMED)

            true
        }

    fun move(
        detectionId: Uuid,
        toProfileId: Uuid,
    ): Boolean =
        transaction(database) {
            val owner = captureRepository.detectionOwner(detectionId) ?: return@transaction false
            if (catRepository.profile(toProfileId) == null) return@transaction false

            adminRepository.setProfile(detectionId, toProfileId)
            adminRepository.setState(detectionId, DetectionIdentityState.CONFIRMED)
            cleanupService.cleanUpProfile(owner.profileId)

            true
        }

    fun newCat(detectionId: Uuid): Uuid? =
        transaction(database) {
            val owner = captureRepository.detectionOwner(detectionId) ?: return@transaction null
            val newProfileId = catRepository.createProfile()

            adminRepository.setProfile(detectionId, newProfileId)
            adminRepository.setState(detectionId, DetectionIdentityState.CONFIRMED)
            cleanupService.cleanUpProfile(owner.profileId)

            newProfileId
        }

    fun merge(
        fromProfileId: Uuid,
        intoProfileId: Uuid,
    ): Boolean =
        transaction(database) {
            if (fromProfileId == intoProfileId) return@transaction false
            if (catRepository.profile(fromProfileId) == null || catRepository.profile(intoProfileId) == null) return@transaction false

            adminRepository.confirmAllOf(fromProfileId)
            adminRepository.moveAll(fromProfileId, intoProfileId)
            cleanupService.cleanUpProfile(fromProfileId)

            true
        }

    fun rename(
        profileId: Uuid,
        name: String?,
    ): Boolean =
        transaction(database) {
            if (catRepository.profile(profileId) == null) return@transaction false

            adminRepository.rename(profileId, name?.trim()?.takeIf { it.isNotEmpty() })

            true
        }

    fun setThumbnail(
        profileId: Uuid,
        captureId: Uuid,
    ): Boolean =
        transaction(database) {
            if (captureRepository.detectionsOf(captureId).none { it.profileId == profileId }) return@transaction false
            adminRepository.setCover(profileId, captureId)

            true
        }
}
