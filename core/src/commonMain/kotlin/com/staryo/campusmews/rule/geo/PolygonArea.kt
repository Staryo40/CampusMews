package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.math.abs

fun polygonArea(polygon: List<GeoLocation>): Double {
    var sum = 0.0
    for (i in 0..<polygon.size) {
        val v1 = polygon[i]
        val v2 = polygon[(i + 1) % polygon.size]
        sum += v1.lon * v2.lat - v1.lat * v2.lon
    }
    return abs(sum) / 2
}
