package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone

fun captureZone(
    point: GeoLocation,
    zones: List<Zone>,
): Zone? = pointZones(point, zones).minByOrNull { polygonArea(it.shape) }
