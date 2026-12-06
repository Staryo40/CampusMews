package com.staryo.campusmews.feature.cat.service

import com.staryo.campusmews.feature.cat.repository.CatRepository
import com.staryo.campusmews.feature.cat.repository.ProfileRow
import com.staryo.campusmews.feature.cat.repository.SightingRow
import com.staryo.campusmews.feature.cat.rule.displayName
import com.staryo.campusmews.feature.cat.rule.medoid
import com.staryo.campusmews.feature.collection.repository.CollectionRepository
import com.staryo.campusmews.feature.collection.rule.isCollected
import com.staryo.campusmews.feature.common.rule.daysMetOf
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.model.cat.CatDetail
import com.staryo.campusmews.model.cat.CatPhoto
import com.staryo.campusmews.model.cat.CatSighting
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.rule.geo.captureLocationName
import com.staryo.campusmews.rule.geo.catLocationTags
import com.staryo.campusmews.rule.geo.catPlaceholderZone
import com.staryo.campusmews.storage.ImageUrls
import com.staryo.campusmews.storage.thumbKeyOf
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.time.Instant
import kotlin.uuid.Uuid

class CatService(
    private val database: Database,
    private val catRepository: CatRepository,
    private val collectionRepository: CollectionRepository,
    private val zoneRepository: ZoneRepository,
    private val imageUrls: ImageUrls,
) {
    fun summaries(viewerId: Uuid?): List<CatSummary> =
        transaction(database) {
            val context = loadCatContext(visibleSightings(catRepository.publicSightings(), viewerId), viewerId)

            catRepository.profiles().mapNotNull { buildSummary(it, context) }
        }

    fun summary(
        id: Uuid,
        viewerId: Uuid?,
    ): CatSummary? =
        transaction(database) {
            val profile = catRepository.profile(id) ?: return@transaction null

            buildSummary(profile, loadCatContext(visibleSightingsOf(id, viewerId), viewerId))
        }

    fun detail(
        id: Uuid,
        viewerId: Uuid?,
    ): CatDetail? =
        transaction(database) {
            val profile = catRepository.profile(id) ?: return@transaction null
            val context = loadCatContext(visibleSightingsOf(id, viewerId), viewerId)
            val summary = buildSummary(profile, context) ?: return@transaction null

            val sightings = context.sightingsByProfile.getValue(id).distinctBy { it.captureId }
            val cover = sightings.first { it.captureId == context.coverOf(profile) }
            val photos =
                (listOf(cover) + sightings.filter { it != cover }.sortedByDescending { it.takenAt })
                    .map {
                        CatPhoto(
                            captureId = it.captureId,
                            imageUrl = imageUrls.urlFor(it.imageKey),
                            takenAt = it.takenAt,
                            location = it.location,
                            locationName = captureLocationName(it.location, context.zones),
                            takenBy = takerOf(it),
                        )
                    }

            CatDetail(summary, photos)
        }

    private fun loadCatContext(
        sightings: List<SightingRow>,
        viewerId: Uuid?,
    ): CatProfileContext =
        CatProfileContext(
            sightingsByProfile = sightings.groupBy { it.profileId },
            detectionCounts = catRepository.detectionCounts(sightings.map { it.captureId }.toSet()),
            zones = zoneRepository.all(),
            meetings = viewerId?.let { meetingsOf(it) },
        )

    fun meetingsOf(viewerId: Uuid): Map<Uuid, List<Instant>> =
        collectionRepository
            .detectionsOf(viewerId)
            .filter { isCollected(it.state, it.isRevealed) }
            .groupBy({ it.profileId }, { it.takenAt })

    private fun visibleSightings(
        publicSightings: List<SightingRow>,
        viewerId: Uuid?,
    ): List<SightingRow> {
        if (viewerId == null) return publicSightings
        val publicProfiles = publicSightings.map { it.profileId }.toSet()

        return publicSightings + catRepository.revealedWildSightingsOf(viewerId).filter { it.profileId !in publicProfiles }
    }

    private fun visibleSightingsOf(
        id: Uuid,
        viewerId: Uuid?,
    ): List<SightingRow> {
        val publicSightings = catRepository.publicSightingsOf(id)
        if (publicSightings.isNotEmpty() || viewerId == null) return publicSightings

        return catRepository.revealedWildSightingsOf(viewerId).filter { it.profileId == id }
    }

    private fun takerOf(sighting: SightingRow): Player? =
        sighting.takerName?.let { name ->
            Player(sighting.takerId, name, sighting.takerAvatarKey?.let { imageUrls.urlFor(it) })
        }

    private fun buildSummary(
        profile: ProfileRow,
        context: CatProfileContext,
    ): CatSummary? {
        val sightings = context.sightingsByProfile[profile.id].orEmpty()
        if (sightings.isEmpty()) return null

        val catSightings = sightings.map { CatSighting(it.location, it.takenAt) }
        val coverId = context.coverOf(profile)
        val cover = sightings.first { it.captureId == coverId }

        return CatSummary(
            id = profile.id,
            displayName =
                displayName(
                    profile.name,
                    profile.number,
                    catPlaceholderZone(catSightings, context.zones),
                ),
            coverUrl = imageUrls.urlFor(cover.imageKey),
            coverThumbUrl = imageUrls.urlFor(thumbKeyOf(cover.imageKey)),
            coverBox = cover.box,
            zoneNames = catLocationTags(catSightings, context.zones),
            lastSeenAt = sightings.maxOf { it.takenAt },
            pin = medoid(sightings.map { it.location })!!,
            caughtByMe = context.meetings?.let { profile.id in it },
            timesMet = context.meetings?.let { daysMetOf(it[profile.id].orEmpty()) },
            confirmed = sightings.any { it.public },
        )
    }
}
