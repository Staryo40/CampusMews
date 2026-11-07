package com.staryo.catgo.rule.geo

import com.staryo.catgo.model.cat.CatSighting
import com.staryo.catgo.model.map.Zone

fun catPlaceholderZone(sightings: List<CatSighting>, zones: List<Zone>): String {
    val rankedZones = rankZonesBySightings(sightings, zones)
    return rankedZones.firstOrNull()?.name ?: "ITB Campus"
}
