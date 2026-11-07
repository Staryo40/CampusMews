package com.staryo.catgo.rule.geo

import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.model.map.Zone

fun captureLocationName(point: GeoLocation, zones: List<Zone>): String {
    val tagZones = pointZones(point, zones)
    val minZone: Zone? = tagZones.minByOrNull { polygonArea(it.shape) }
    return minZone?.name ?: "ITB Campus"
}
