package com.staryo.catgo.feature.cat.service

import com.staryo.catgo.feature.cat.repository.CatRepository
import com.staryo.catgo.feature.cat.repository.ProfileRow
import com.staryo.catgo.feature.cat.repository.SightingRow
import com.staryo.catgo.feature.cat.rule.chooseCover
import com.staryo.catgo.feature.cat.rule.displayName
import com.staryo.catgo.feature.cat.rule.medoid
import com.staryo.catgo.feature.cat.rule.placeholderNumbers
import com.staryo.catgo.feature.zone.repository.ZoneRepository
import com.staryo.catgo.model.cat.CatDetail
import com.staryo.catgo.model.cat.CatPhoto
import com.staryo.catgo.model.cat.CatSighting
import com.staryo.catgo.model.cat.CatSummary
import com.staryo.catgo.model.map.Zone
import com.staryo.catgo.rule.geo.catLocationTags
import com.staryo.catgo.rule.geo.catPlaceholderZone
import com.staryo.catgo.storage.ImageUrls
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.uuid.Uuid

class CatService(
    private val database: Database,
    private val catRepository: CatRepository,
    private val zoneRepository: ZoneRepository,
    private val imageUrls: ImageUrls,
) {
    fun summaries(): List<CatSummary> = transaction(database) {
        val context = loadContext(catRepository.publicSightings())
        
        catRepository.profiles().mapNotNull { buildSummary(it, context) }
    }

    fun summary(id: Uuid): CatSummary? = transaction(database) {
        val profile = catRepository.profile(id) ?: return@transaction null
        
        buildSummary(profile, loadContext(catRepository.publicSightingsOf(id)))
    }

    fun detail(id: Uuid): CatDetail? = transaction(database) {
        val profile = catRepository.profile(id) ?: return@transaction null
        val context = loadContext(catRepository.publicSightingsOf(id))
        val summary = buildSummary(profile, context) ?: return@transaction null
        
        val sightings = context.sightingsByProfile.getValue(id).distinctBy { it.captureId }
        val cover = sightings.first { it.captureId == context.coverOf(profile) }
        val photos = (listOf(cover) + sightings.filter { it != cover }.sortedByDescending { it.takenAt })
            .map { CatPhoto(it.captureId, imageUrls.urlFor(it.imageKey), it.takenAt, it.location) }
            
        CatDetail(summary, photos)
    }

    private class Context(
        val sightingsByProfile: Map<Uuid, List<SightingRow>>,
        val detectionCounts: Map<Uuid, Int>,
        val numbers: Map<Uuid, Int>,
        val zones: List<Zone>,
    ) {
        fun coverOf(profile: ProfileRow): Uuid? = chooseCover(profile.coverCaptureId, sightingsByProfile[profile.id].orEmpty(), detectionCounts)
    }

    private fun loadContext(sightings: List<SightingRow>): Context = Context(
        sightingsByProfile = sightings.groupBy { it.profileId },
        detectionCounts = catRepository.detectionCounts(sightings.map { it.captureId }.toSet()),
        numbers = placeholderNumbers(catRepository.profiles()),
        zones = zoneRepository.all(),
    )

    private fun buildSummary(profile: ProfileRow, context: Context): CatSummary? {
        val sightings = context.sightingsByProfile[profile.id].orEmpty()
        if (sightings.isEmpty()) return null
        
        val catSightings = sightings.map { CatSighting(it.location, it.takenAt) }
        val coverId = context.coverOf(profile)
        val cover = sightings.first { it.captureId == coverId }
        
        return CatSummary(
            id = profile.id,
            displayName = displayName(
                profile.name,
                context.numbers.getValue(profile.id),
                catPlaceholderZone(catSightings, context.zones),
            ),
            coverUrl = imageUrls.urlFor(cover.imageKey),
            zoneNames = catLocationTags(catSightings, context.zones),
            lastSeenAt = sightings.maxOf { it.takenAt },
            pin = medoid(sightings.map { it.location })!!,
            // TODO: fill caughtByMe once the collection rule exists
            caughtByMe = null,
        )
    }
}
