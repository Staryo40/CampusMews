package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.cat.CatSighting
import com.staryo.campusmews.model.map.Zone
import kotlin.time.Instant

private data class ZoneSightings(
    val zone: Zone,
    val count: Int,
    val earliest: Instant,
)

internal fun rankZonesBySightings(sightings: List<CatSighting>, zones: List<Zone>): List<Zone> {
    return zones
        .mapNotNull { zone ->
            val inside = sightings.filter { isPointInsidePolygon(it.location, zone.shape) }
            if (inside.isEmpty()) null else ZoneSightings(zone, inside.size, inside.minOf { it.takenAt })
        }
        .sortedWith(compareByDescending<ZoneSightings> { it.count }.thenBy { it.earliest })
        .map { it.zone }
}
