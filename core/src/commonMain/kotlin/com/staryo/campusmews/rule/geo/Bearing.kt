package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// clockwise from north, in [0, 360)
fun bearingDegrees(
    from: GeoLocation,
    to: GeoLocation,
): Double {
    val lat1 = radians(from.lat)
    val lat2 = radians(to.lat)
    val dLon = radians(to.lon - from.lon)
    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    val degrees = atan2(y, x) * 180 / PI

    return (degrees + 360) % 360
}
