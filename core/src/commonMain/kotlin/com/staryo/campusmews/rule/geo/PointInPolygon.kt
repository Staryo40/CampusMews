package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.math.abs

private const val EPSILON = 1e-12

fun isPointInsidePolygon(
    point: GeoLocation,
    polygon: List<GeoLocation>,
): Boolean {
    // ray casting algo
    var counter = 0
    val n = polygon.size

    if (n < 3) return false

    for (i in 0 until n) {
        val v1 = polygon[i]
        val v2 = polygon[(i + 1) % n]
        if (isOnSegment(point, v1, v2)) return true
        if ((point.lat < v1.lat) != (point.lat < v2.lat) && (point.lon < xProjectToEdge(point, v1, v2))) {
            counter += 1
        }
    }

    return counter % 2 == 1
}

private fun xProjectToEdge(
    point: GeoLocation,
    v1: GeoLocation,
    v2: GeoLocation,
): Double = v1.lon + ((point.lat - v1.lat) / (v2.lat - v1.lat)) * (v2.lon - v1.lon)

private fun isOnSegment(
    p: GeoLocation,
    a: GeoLocation,
    b: GeoLocation,
): Boolean {
    val cross = (b.lon - a.lon) * (p.lat - a.lat) - (b.lat - a.lat) * (p.lon - a.lon)
    if (abs(cross) > EPSILON) return false
    return p.lon in minOf(a.lon, b.lon)..maxOf(a.lon, b.lon) &&
        p.lat in minOf(a.lat, b.lat)..maxOf(a.lat, b.lat)
}
