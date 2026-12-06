package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.CampusEntrance

private const val NEAR_LIMIT_M = 500.0
private const val FAR_LIMIT_M = 20_000.0

sealed interface OutsideTier {
    data class Near(
        val entrance: CampusEntrance,
        val distanceM: Double,
    ) : OutsideTier

    data class Far(
        val bearingDegrees: Double,
    ) : OutsideTier

    data object Away : OutsideTier
}

fun outsideTierOf(
    point: GeoLocation,
    boundary: CampusBoundary,
    entrances: List<CampusEntrance>,
): OutsideTier {
    val entrance = closestEntrance(point, entrances)
    val distance = haversineM(point, entrance.location)

    return when {
        distance < NEAR_LIMIT_M -> OutsideTier.Near(entrance, distance)
        distance <= FAR_LIMIT_M -> OutsideTier.Far(bearingDegrees(centreOf(boundary), point))
        else -> OutsideTier.Away
    }
}

private fun centreOf(boundary: CampusBoundary): GeoLocation =
    GeoLocation(boundary.shape.map { it.lat }.average(), boundary.shape.map { it.lon }.average())
