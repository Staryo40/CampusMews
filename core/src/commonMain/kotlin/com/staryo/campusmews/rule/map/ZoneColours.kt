package com.staryo.campusmews.rule.map

import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.rule.geo.isPointInsidePolygon
import com.staryo.campusmews.rule.geo.radians
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.uuid.Uuid

const val NEIGHBOUR_TOLERANCE_M = 1.5

private const val METRES_PER_DEGREE = 111_320.0

// greedy colouring in smallest-last order; neighbours get different colours while the palette allows
fun zoneColours(
    zones: List<Zone>,
    colours: Int,
): Map<Uuid, Int> {
    val neighbours = neighboursOf(zones)
    val remaining = zones.indices.toMutableSet()
    val removal = mutableListOf<Int>()
    while (remaining.isNotEmpty()) {
        val next = remaining.minWith(compareBy<Int> { i -> neighbours[i].count { it in remaining } }.thenBy { it })
        removal += next
        remaining -= next
    }

    val colourOf = mutableMapOf<Int, Int>()
    for (i in removal.asReversed()) {
        val used = neighbours[i].mapNotNull { colourOf[it] }
        colourOf[i] = (0 until colours).firstOrNull { it !in used }
            ?: (0 until colours).minWith(compareBy<Int> { colour -> used.count { it == colour } }.thenBy { it })
    }
    return zones.indices.associate { zones[it].id to colourOf.getValue(it) }
}

internal fun areNeighbours(
    a: List<GeoLocation>,
    b: List<GeoLocation>,
    toleranceM: Double = NEIGHBOUR_TOLERANCE_M,
): Boolean {
    if (a.isEmpty() || b.isEmpty()) return false
    val lat0 = a.first().lat
    val pa = a.map { metres(it, lat0) }
    val pb = b.map { metres(it, lat0) }
    if (!boxesTouch(pa, pb, toleranceM)) return false

    return pa.any { distanceToRing(it, pb) <= toleranceM } ||
        pb.any { distanceToRing(it, pa) <= toleranceM } ||
        a.any { isPointInsidePolygon(it, b) } ||
        b.any { isPointInsidePolygon(it, a) }
}

private fun neighboursOf(zones: List<Zone>): List<Set<Int>> {
    val neighbours = List(zones.size) { mutableSetOf<Int>() }
    for (i in zones.indices) {
        for (j in i + 1 until zones.size) {
            if (areNeighbours(zones[i].shape, zones[j].shape)) {
                neighbours[i] += j
                neighbours[j] += i
            }
        }
    }
    return neighbours
}

private fun metres(
    location: GeoLocation,
    lat0: Double,
): Spot = Spot(location.lon * METRES_PER_DEGREE * cos(radians(lat0)), location.lat * METRES_PER_DEGREE)

private fun boxesTouch(
    a: List<Spot>,
    b: List<Spot>,
    margin: Double,
): Boolean =
    a.minOf { it.x } - margin <= b.maxOf { it.x } && b.minOf { it.x } - margin <= a.maxOf { it.x } &&
        a.minOf { it.y } - margin <= b.maxOf { it.y } && b.minOf { it.y } - margin <= a.maxOf { it.y }

private fun distanceToRing(
    point: Spot,
    ring: List<Spot>,
): Double = ring.indices.minOf { distanceToSegment(point, ring[it], ring[(it + 1) % ring.size]) }

private fun distanceToSegment(
    p: Spot,
    a: Spot,
    b: Spot,
): Double {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val lengthSquared = dx * dx + dy * dy
    val t = if (lengthSquared == 0.0) 0.0 else (((p.x - a.x) * dx + (p.y - a.y) * dy) / lengthSquared).coerceIn(0.0, 1.0)
    return hypot(p.x - a.x - t * dx, p.y - a.y - t * dy)
}
