package com.staryo.campusmews.feature.admin.service.profile

import com.staryo.campusmews.feature.admin.repository.AdminRepository
import com.staryo.campusmews.feature.admin.service.adminNames
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.storage.ImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class AdminProfileService(
    private val database: Database,
    private val adminRepository: AdminRepository,
    private val catRepository: CatRepository,
    private val zoneRepository: ZoneRepository,
    private val imageUrls: ImageUrls,
) {
    fun profiles(): List<AdminProfile> =
        transaction(database) {
            val profiles = catRepository.profiles()
            val photos = adminRepository.photos()
            val names = adminNames(profiles, photos, zoneRepository.all())
            val photosByProfile = photos.groupBy { it.profileId }

            profiles.map { profile ->
                AdminProfile(
                    id = profile.id,
                    name = profile.name,
                    displayName = names.getValue(profile.id),
                    chosenCoverCaptureId = profile.coverCaptureId,
                    photos =
                        photosByProfile[profile.id]
                            .orEmpty()
                            .sortedByDescending { it.takenAt }
                            .map {
                                AdminPhoto(
                                    detectionId = it.detectionId,
                                    captureId = it.captureId,
                                    imageUrl = imageUrls.urlFor(it.imageKey),
                                    takenAt = it.takenAt,
                                    location = it.location,
                                    box = it.box,
                                    state = it.state,
                                )
                            },
                )
            }
        }
}
