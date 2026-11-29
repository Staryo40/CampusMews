package com.staryo.campusmews.feature.cat.service

import com.staryo.campusmews.feature.cat.repository.ProfileRow
import com.staryo.campusmews.feature.cat.repository.SightingRow
import com.staryo.campusmews.feature.cat.rule.chooseCover
import com.staryo.campusmews.model.map.Zone
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class CatProfileContext(
    val sightingsByProfile: Map<Uuid, List<SightingRow>>,
    val detectionCounts: Map<Uuid, Int>,
    val numbers: Map<Uuid, Int>,
    val zones: List<Zone>,
    val meetings: Map<Uuid, List<Instant>>?,
) {
    fun coverOf(profile: ProfileRow): Uuid? = chooseCover(profile.coverCaptureId, sightingsByProfile[profile.id].orEmpty(), detectionCounts)
}
