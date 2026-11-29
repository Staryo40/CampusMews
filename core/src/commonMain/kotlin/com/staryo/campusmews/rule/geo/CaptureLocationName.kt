package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone

fun captureLocationName(point: GeoLocation, zones: List<Zone>): String {
    return captureZone(point, zones)?.name ?: "ITB Campus"
}
