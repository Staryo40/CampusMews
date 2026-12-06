package com.staryo.campusmews.feature.admin.service.review

import com.staryo.campusmews.feature.admin.repository.AdminGalleryRow
import com.staryo.campusmews.feature.admin.repository.AdminRepository
import com.staryo.campusmews.feature.admin.repository.ReviewDetectionRow
import com.staryo.campusmews.feature.admin.rule.SuggestionCandidate
import com.staryo.campusmews.feature.admin.rule.rankSuggestions
import com.staryo.campusmews.feature.admin.service.adminNames
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.capture.rule.match.MatchSettings
import com.staryo.campusmews.feature.capture.rule.match.rank.rankProfiles
import com.staryo.campusmews.feature.capture.rule.match.score.ScoreFormula
import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.storage.ImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

private const val ADMIN_SUGGESTIONS = 10
private const val CANDIDATE_POOL = 20
private const val SUGGESTION_BAND = 0.03

class ReviewService(
    private val database: Database,
    private val adminRepository: AdminRepository,
    private val catRepository: CatRepository,
    private val zoneRepository: ZoneRepository,
    private val identifier: Identifier,
    private val imageUrls: ImageUrls,
    private val matchSettings: MatchSettings,
    private val formula: ScoreFormula,
) {
    fun queue(): List<ReviewItem> =
        transaction(database) {
            val version = identifier.embeddingVersion
            val gallery = adminRepository.gallery(version)
            val sightings = gallery.groupingBy { it.entry.profileId }.eachCount()
            val names = adminNames(catRepository.profiles(), adminRepository.photos(), zoneRepository.all())

            adminRepository
                .unconfirmedDetections(version)
                .map { reviewItem(it, gallery, sightings, names) }
                .sortedBy { it.bestScore ?: Double.NEGATIVE_INFINITY }
        }

    private fun reviewItem(
        detection: ReviewDetectionRow,
        gallery: List<AdminGalleryRow>,
        sightings: Map<Uuid, Int>,
        names: Map<Uuid, String>,
    ): ReviewItem {
        val others = gallery.filter { it.detectionId != detection.detectionId }.map { it.entry }
        val ranking = rankProfiles(detection.vector, detection.location, others, matchSettings, formula)
        val candidates = ranking.take(CANDIDATE_POOL).map { SuggestionCandidate(it, sightings[it.profileId] ?: 0) }

        return ReviewItem(
            detectionId = detection.detectionId,
            captureId = detection.captureId,
            imageUrl = imageUrls.urlFor(detection.imageKey),
            box = detection.box,
            state = detection.state,
            profileId = detection.profileId,
            profileName = names.getValue(detection.profileId),
            bestScore = ranking.firstOrNull()?.score,
            suggestions =
                rankSuggestions(candidates, SUGGESTION_BAND).take(ADMIN_SUGGESTIONS).map {
                    Suggestion(
                        profileId = it.score.profileId,
                        name = names.getValue(it.score.profileId),
                        score = it.score.score,
                        appearance = it.score.appearance,
                        distanceM = it.score.distanceM,
                        sightings = it.sightings,
                    )
                },
        )
    }
}
