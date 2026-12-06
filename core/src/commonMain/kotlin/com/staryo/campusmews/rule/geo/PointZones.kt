package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone

fun pointZones(
    point: GeoLocation,
    zones: List<Zone>,
): List<Zone> =
    zones.filter {
        isPointInsidePolygon(point, it.shape)
    }
