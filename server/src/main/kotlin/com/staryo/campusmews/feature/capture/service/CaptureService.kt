package com.staryo.campusmews.feature.capture.service

import com.staryo.campusmews.config.CaptureConfig
import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.service.CatService
import com.staryo.campusmews.feature.capture.repository.CaptureDetectionRow
import com.staryo.campusmews.feature.capture.repository.CaptureRepository
import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.common.rule.image.encodeJpeg
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.feature.capture.rule.match.MatchSettings
import com.staryo.campusmews.feature.capture.rule.match.decide.decide
import com.staryo.campusmews.feature.capture.rule.match.rank.GalleryEntry
import com.staryo.campusmews.feature.capture.rule.match.rank.rankProfiles
import com.staryo.campusmews.feature.capture.rule.match.score.ScoreFormula
import com.staryo.campusmews.feature.capture.rule.reveal.DetectionOutcome
import com.staryo.campusmews.feature.capture.rule.reveal.planReveal
import com.staryo.campusmews.feature.capture.rule.reveal.revealTierOf
import com.staryo.campusmews.feature.collection.rule.isCollected
import com.staryo.campusmews.feature.common.rule.isFirstGuessShown
import com.staryo.campusmews.feature.common.rule.timesMetOf
import com.staryo.campusmews.feature.common.service.CleanupService
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import com.staryo.campusmews.model.capture.FirstGuess
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.rule.geo.captureLocationName
import com.staryo.campusmews.rule.geo.isPointInsidePolygon
import com.staryo.campusmews.storage.ImageStore
import com.staryo.campusmews.storage.ImageUrls
import kotlin.time.Instant
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.sql.SQLException
import kotlin.uuid.Uuid

private const val UNIQUE_VIOLATION = "23505"

class CaptureService(
    private val database: Database,
    private val config: CaptureConfig,
    private val identifier: Identifier,
    private val captureRepository: CaptureRepository,
    private val catRepository: CatRepository,
    private val catService: CatService,
    private val zoneRepository: ZoneRepository,
    private val imageStore: ImageStore,
    private val imageUrls: ImageUrls,
    private val matchSettings: MatchSettings,
    private val formula: ScoreFormula,
    private val cleanupService: CleanupService,
) {
    fun upload(shooterId: Uuid, imageBytes: ByteArray, location: GeoLocation, uploadId: Uuid? = null): CaptureSummary {
        if (uploadId != null) storedSummary(shooterId, uploadId)?.let { return it }
        if (config.geofenceEnabled && !isPointInsidePolygon(location, CampusBoundary.Default.shape)) {
            throw CaptureRejected(ErrorCode.OUTSIDE_CAMPUS)
        }
        
        val cats = identifier.identify(imageBytes)
        if (cats.isEmpty()) throw CaptureRejected(ErrorCode.CAPTURE_NOT_PROCESSED)
        
        val imageKey = "captures/${Uuid.random()}.jpg"
        imageStore.save(imageKey, encodeJpeg(loadUprightImage(imageBytes)))
        
        return try {
            transaction(database) {
                val captureId = storeCapture(shooterId, imageKey, location, cats, uploadId)
                
                summaryOf(captureId, shooterId)!!
            }
        } catch (e: Exception) {
            imageStore.delete(imageKey)
            if (uploadId != null && isUniqueViolation(e)) storedSummary(shooterId, uploadId)?.let { return it }
            throw e
        }
    }

    fun summary(captureId: Uuid, viewerId: Uuid): CaptureSummary? = transaction(database) {
        summaryOf(captureId, viewerId)
    }

    fun delete(captureId: Uuid, shooterId: Uuid): Boolean {
        var imageKey: String? = null
        val deleted = transaction(database) {
            val capture = captureRepository.capture(captureId)
            if (capture == null || capture.shooterId != shooterId) return@transaction false
            val profileIds = captureRepository.detectionsOf(captureId).map { it.profileId }.toSet()
            
            captureRepository.deleteCapture(captureId)
            profileIds.forEach { cleanupService.cleanUpProfile(it) }
            imageKey = capture.imageKey
            true
        }
        imageKey?.let { imageStore.delete(it) }
        
        return deleted
    }

    private fun storedSummary(shooterId: Uuid, uploadId: Uuid): CaptureSummary? = transaction(database) {
        captureRepository.captureIdForUpload(shooterId, uploadId)?.let { summaryOf(it, shooterId) }
    }

    private fun storeCapture(shooterId: Uuid, imageKey: String, location: GeoLocation, cats: List<IdentifiedCat>, uploadId: Uuid?): Uuid {
        val gallery = captureRepository.gallery(cats.first().embeddingVersion)
        val outcomes = cats.map { outcomeOf(it, location, gallery) }
        val main = planReveal(outcomes)!!.main
        val captureId = captureRepository.insertCapture(shooterId, imageKey, location, uploadId)
        val stored = mutableListOf<Pair<Uuid, Uuid>>()
        
        for ((cat, outcome) in cats.zip(outcomes)) {
            val profileId = outcome.decision.profileId ?: catRepository.createProfile()
            val detectionId = captureRepository.insertDetection(
                captureId = captureId,
                box = cat.box,
                profileId = profileId,
                state = outcome.decision.state,
                isRevealed = outcome === main,
            )
            captureRepository.insertEmbedding(detectionId, cat.embeddingVersion, cat.embedding)
            stored += detectionId to profileId
        }
        // names are frozen once every detection exists, so placeholder names see this photo's sightings
        for ((detectionId, profileId) in stored) {
            captureRepository.setRevealedName(detectionId, catService.summary(profileId, shooterId)?.displayName)
        }
        
        return captureId
    }

    private fun outcomeOf(cat: IdentifiedCat, location: GeoLocation, gallery: List<GalleryEntry>): DetectionOutcome {
        val ranking = rankProfiles(cat.embedding, location, gallery, matchSettings, formula)
        
        return DetectionOutcome(cat.box, cat.detectorScore, decide(ranking, matchSettings))
    }

    private fun summaryOf(captureId: Uuid, viewerId: Uuid): CaptureSummary? {
        val capture = captureRepository.capture(captureId) ?: return null
        if (capture.shooterId != viewerId) return null
        
        val shown = captureRepository.detectionsOf(captureId).filter { isCollected(it.state, it.isRevealed) }
        val meetings = catService.meetingsOf(viewerId)
        val main = shown.firstOrNull { it.isRevealed } ?: shown.firstOrNull() ?: return null
        val others = shown.filter { it != main }.sortedBy { tierOrder(it.state) }
        
        return CaptureSummary(
            captureId = capture.id,
            imageUrl = imageUrls.urlFor(capture.imageKey),
            takenAt = capture.takenAt,
            location = capture.location,
            locationName = captureLocationName(capture.location, zoneRepository.all()),
            main = revealOf(main, viewerId, capture.takenAt, meetings) ?: return null,
            others = others.mapNotNull { revealOf(it, viewerId, capture.takenAt, meetings) },
        )
    }

    private fun revealOf(detection: CaptureDetectionRow, viewerId: Uuid, takenAt: Instant, meetings: Map<Uuid, List<Instant>>): CatReveal? {
        val cat = catService.summary(detection.profileId, viewerId) ?: return null
        val photoTimes = meetings[detection.profileId].orEmpty()
        val met = timesMetOf(photoTimes, takenAt)
        
        return CatReveal(
            box = detection.box,
            tier = revealTierOf(detection.state),
            cat = cat,
            timesMet = met.days,
            metAgainToday = met.againToday,
            firstMetAt = photoTimes.minOrNull() ?: takenAt,
            firstGuess = firstGuessOf(detection, viewerId),
        )
    }

    private fun firstGuessOf(detection: CaptureDetectionRow, viewerId: Uuid): FirstGuess? {
        if (!isFirstGuessShown(detection.revealedProfileId, detection.revealedName, detection.profileId)) return null
        val name = detection.revealedName ?: detection.revealedProfileId?.let { catService.summary(it, viewerId)?.displayName } ?: return null
        
        return FirstGuess(name, revealTierOf(detection.revealedState))
    }

    private fun tierOrder(state: DetectionIdentityState): Int = when (state) {
        DetectionIdentityState.MATCHED, DetectionIdentityState.CONFIRMED -> 0
        DetectionIdentityState.SUSPECTED -> 1
        DetectionIdentityState.WILD -> 2
    }
}

private fun isUniqueViolation(e: Throwable): Boolean =
    generateSequence(e) { it.cause }.any { it is SQLException && it.sqlState == UNIQUE_VIOLATION }
