package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.cat.CatSighting
import com.staryo.campusmews.model.map.Zone

fun catLocationTags(
    sightings: List<CatSighting>,
    zones: List<Zone>,
): List<String> {
    val rankedZones = rankZonesBySightings(sightings, zones)
    return rankedZones.map { it.name }
}
