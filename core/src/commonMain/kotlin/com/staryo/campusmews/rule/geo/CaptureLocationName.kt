package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone

fun captureLocationName(point: GeoLocation, zones: List<Zone>): String {
    val tagZones = pointZones(point, zones)
    val minZone: Zone? = tagZones.minByOrNull { polygonArea(it.shape) }
    return minZone?.name ?: "ITB Campus"
}
