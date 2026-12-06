package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.cat.CatSighting
import com.staryo.campusmews.model.map.Zone

fun catPlaceholderZone(
    sightings: List<CatSighting>,
    zones: List<Zone>,
): String {
    val rankedZones = rankZonesBySightings(sightings, zones)
    return rankedZones.firstOrNull()?.name ?: "ITB Campus"
}
