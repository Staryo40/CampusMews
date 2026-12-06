package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val EARTH_RADIUS_M = 6_371_000.0

fun haversineM(
    a: GeoLocation,
    b: GeoLocation,
): Double {
    val lat1 = radians(a.lat)
    val lat2 = radians(b.lat)
    val dLat = lat2 - lat1
    val dLon = radians(b.lon - a.lon)
    val h = sin(dLat / 2) * sin(dLat / 2) + cos(lat1) * cos(lat2) * sin(dLon / 2) * sin(dLon / 2)

    return 2 * EARTH_RADIUS_M * asin(sqrt(h))
}

internal fun radians(degrees: Double): Double = degrees * PI / 180
