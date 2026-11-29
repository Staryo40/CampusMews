package com.staryo.campusmews.feature.collection.service

import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.collection.repository.ViewerDetectionRow
import com.staryo.campusmews.feature.collection.rule.isCollected
import com.staryo.campusmews.feature.common.rule.isFirstGuessShown
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.player.PlayerStats
import com.staryo.campusmews.rule.geo.captureLocationName
import com.staryo.campusmews.storage.ImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

class CollectionService(
    private val database: Database,
    private val collectionRepository: CollectionRepository,
    private val catService: CatService,
    private val imageUrls: ImageUrls,
    private val zoneRepository: ZoneRepository,
) {
    fun personalCollection(viewerId: Uuid): List<CatSummary> = transaction(database) {
        catService.summaries(viewerId).filter { it.caughtByMe == true }
    }

    fun stats(viewerId: Uuid): PlayerStats = transaction(database) {
        PlayerStats(
            catsCaught = personalCollection(viewerId).size,
            captures = collectionRepository.captureCount(viewerId).toInt(),
        )
    }

    fun history(viewerId: Uuid): List<CaptureHistoryEntry> = transaction(database) {
        val names = catService.summaries(viewerId).associate { it.id to it.displayName }
        val zones = zoneRepository.all()
        val detectionsByCapture = collectionRepository.detectionsOf(viewerId).groupBy { it.captureId }

        collectionRepository.capturesOf(viewerId).mapNotNull { capture ->
            val shown = detectionsByCapture[capture.id].orEmpty().filter { isCollected(it.state, it.isRevealed) }
            val main = shown.firstOrNull { it.isRevealed } ?: shown.firstOrNull() ?: return@mapNotNull null
            
            CaptureHistoryEntry(
                captureId = capture.id,
                takenAt = capture.takenAt,
                thumbnailUrl = imageUrls.urlFor(capture.imageKey),
                catCount = shown.size,
                mainCatName = names[main.profileId] ?: return@mapNotNull null,
                locationName = captureLocationName(capture.location, zones),
                catIds = listOf(main.profileId) + shown.filter { it != main }.map { it.profileId },
                firstGuessName = firstGuessNameOf(main, names),
            )
        }
    }

    private fun firstGuessNameOf(detection: ViewerDetectionRow, names: Map<Uuid, String>): String? {
        if (!isFirstGuessShown(detection.revealedProfileId, detection.revealedName, detection.profileId)) return null
        
        return detection.revealedName ?: detection.revealedProfileId?.let { names[it] }
    }
}
