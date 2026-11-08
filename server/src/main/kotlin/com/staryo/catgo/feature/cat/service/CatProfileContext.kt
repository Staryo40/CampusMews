package com.staryo.catgo.feature.cat.service

import com.staryo.catgo.feature.cat.repository.ProfileRow
import com.staryo.catgo.feature.cat.repository.SightingRow
import com.staryo.catgo.feature.cat.rule.chooseCover
import com.staryo.catgo.model.map.Zone
import kotlin.uuid.Uuid

internal class CatProfileContext(
    val sightingsByProfile: Map<Uuid, List<SightingRow>>,
    val detectionCounts: Map<Uuid, Int>,
    val numbers: Map<Uuid, Int>,
    val zones: List<Zone>,
    val collected: Set<Uuid>?,
) {
    fun coverOf(profile: ProfileRow): Uuid? = chooseCover(profile.coverCaptureId, sightingsByProfile[profile.id].orEmpty(), detectionCounts)
}
