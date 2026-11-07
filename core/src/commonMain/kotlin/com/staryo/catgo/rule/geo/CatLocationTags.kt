package com.staryo.catgo.rule.geo

import com.staryo.catgo.model.cat.CatSighting
import com.staryo.catgo.model.map.Zone

fun catLocationTags(sightings: List<CatSighting>, zones: List<Zone>): List<String> {
    val rankedZones = rankZonesBySightings(sightings, zones)
    return rankedZones.map { it.name }
}
