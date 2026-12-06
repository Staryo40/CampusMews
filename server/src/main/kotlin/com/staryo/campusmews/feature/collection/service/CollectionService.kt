package com.staryo.campusmews.feature.collection.service

import com.staryo.campusmews.feature.capture.rule.reveal.revealTierOf
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.collection.repository.ViewerDetectionRow
import com.staryo.campusmews.feature.collection.rule.isCollected
import com.staryo.campusmews.feature.collection.rule.metMostOf
import com.staryo.campusmews.feature.collection.rule.photosThisMonthOf
import com.staryo.campusmews.feature.collection.rule.photosThisWeekOf
import com.staryo.campusmews.feature.collection.rule.rarestOf
import com.staryo.campusmews.feature.collection.rule.zoneTalliesOf
import com.staryo.campusmews.feature.common.rule.isFirstGuessShown
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.capture.FirstGuess
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.player.CatCount
import com.staryo.campusmews.model.player.PlayerStats
import com.staryo.campusmews.model.player.ZoneCount
import com.staryo.campusmews.rule.geo.captureLocationName
import com.staryo.campusmews.rule.geo.captureZone
import com.staryo.campusmews.storage.ImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.time.Clock
import kotlin.uuid.Uuid

class CollectionService(
    private val database: Database,
    private val collectionRepository: CollectionRepository,
    private val catService: CatService,
    private val imageUrls: ImageUrls,
    private val zoneRepository: ZoneRepository,
) {
    fun personalCollection(viewerId: Uuid): List<CatSummary> =
        transaction(database) {
            catService.summaries(viewerId).filter { it.caughtByMe == true }
        }

    fun stats(viewerId: Uuid): PlayerStats =
        transaction(database) {
            val names = personalCollection(viewerId).associate { it.id to it.displayName }
            val meetings = catService.meetingsOf(viewerId).filterKeys { it in names }
            val shownCaptureIds =
                collectionRepository
                    .detectionsOf(viewerId)
                    .filter {
                        isCollected(it.state, it.isRevealed)
                    }.map { it.captureId }
                    .toSet()
            val photos = collectionRepository.capturesOf(viewerId).filter { it.id in shownCaptureIds }
            val zones = zoneRepository.all()
            val zoneTallies = zoneTalliesOf(photos.map { captureZone(it.location, zones)?.name })
            val now = Clock.System.now()

            PlayerStats(
                catsMet = names.size,
                metMost = metMostOf(meetings)?.let { CatCount(it.catId, names.getValue(it.catId), it.count) },
                rarest =
                    rarestOf(meetings, collectionRepository.collectorCounts(meetings.keys))?.let {
                        CatCount(it.catId, names.getValue(it.catId), it.count)
                    },
                photosThisWeek = photosThisWeekOf(photos.map { it.takenAt }, now),
                photosThisMonth = photosThisMonthOf(photos.map { it.takenAt }, now),
                zones = zoneTallies.map { ZoneCount(it.name, it.photos) },
                favouriteZone = zoneTallies.firstOrNull()?.name,
                exploringSince = collectionRepository.joinedAt(viewerId) ?: now,
            )
        }

    fun history(viewerId: Uuid): List<CaptureHistoryEntry> =
        transaction(database) {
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
                    mainTier = revealTierOf(main.state),
                    mainBox = main.box,
                    locationName = captureLocationName(capture.location, zones),
                    catIds = listOf(main.profileId) + shown.filter { it != main }.map { it.profileId },
                    firstGuess = firstGuessOf(main, names),
                )
            }
        }

    private fun firstGuessOf(
        detection: ViewerDetectionRow,
        names: Map<Uuid, String>,
    ): FirstGuess? {
        if (!isFirstGuessShown(detection.revealedProfileId, detection.revealedName, detection.profileId)) return null
        val name = detection.revealedName ?: detection.revealedProfileId?.let { names[it] } ?: return null

        return FirstGuess(name, revealTierOf(detection.revealedState))
    }
}
