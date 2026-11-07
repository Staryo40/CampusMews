package com.staryo.catgo.rule.geo

import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.model.map.Zone

fun pointZones(point: GeoLocation, zones: List<Zone>): List<Zone> {
    return zones.filter {
        isPointInsidePolygon(point, it.shape)
    }
}
