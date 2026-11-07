package com.staryo.catgo.rule.geo

import com.staryo.catgo.model.cat.CatSighting
import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.model.map.Zone
import kotlin.math.abs
import kotlin.time.Instant
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val EPSILON = 1e-12 

fun isPointInsidePolygon(point: GeoLocation, polygon: List<GeoLocation>): Boolean {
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

fun geoJsonToPolygon(json: JsonElement): List<GeoLocation> {
    val ring = json.jsonObject["coordinates"]!!.jsonArray[0].jsonArray
    val points = ring.map {
        val p = it.jsonArray
        GeoLocation(lat = p[1].jsonPrimitive.double, lon = p[0].jsonPrimitive.double)
    }
    return if (points.size > 1 && points.first() == points.last()) points.dropLast(1) else points
}

fun polygonArea(polygon: List<GeoLocation>): Double {
    var sum = 0.0
    for (i in 0 until polygon.size) {
        val v1 = polygon[i]
        val v2 = polygon[(i + 1) % polygon.size]
        sum += v1.lon * v2.lat - v1.lat * v2.lon
    }
    return abs(sum) / 2
}

fun pointZones(point: GeoLocation, zones: List<Zone>): List<Zone> {
    return zones.filter {
        isPointInsidePolygon(point, it.shape)
    }
}

fun captureLocationName(point: GeoLocation, zones: List<Zone>): String {
    val tagZones = pointZones(point, zones)
    val minZone: Zone? = tagZones.minByOrNull { polygonArea(it.shape) }
    return minZone?.name ?: "ITB Campus"
}

fun catPlaceholderZone(sightings: List<CatSighting>, zones: List<Zone>): String {
    val rankedZones = rankZonesBySightings(sightings, zones)
    return rankedZones.firstOrNull()?.name ?: "ITB Campus"
}

fun catLocationTags(sightings: List<CatSighting>, zones: List<Zone>): List<String> {
    val rankedZones = rankZonesBySightings(sightings, zones)
    return rankedZones.map { it.name }
}

private data class ZoneSightings(
    val zone: Zone,
    val count: Int,
    val earliest: Instant,
)

private fun rankZonesBySightings(sightings: List<CatSighting>, zones: List<Zone>): List<Zone> {
    return zones
        .mapNotNull { zone ->
            val inside = sightings.filter { isPointInsidePolygon(it.location, zone.shape) }
            if (inside.isEmpty()) null else ZoneSightings(zone, inside.size, inside.minOf { it.takenAt })
        }
        .sortedWith(compareByDescending<ZoneSightings> { it.count }.thenBy { it.earliest })
        .map { it.zone }
}

private fun xProjectToEdge(point: GeoLocation, v1: GeoLocation, v2: GeoLocation): Double {
    return v1.lon + ((point.lat - v1.lat) / (v2.lat - v1.lat)) * (v2.lon - v1.lon)
}

private fun isOnSegment(p: GeoLocation, a: GeoLocation, b: GeoLocation): Boolean {    
    val cross = (b.lon - a.lon) * (p.lat - a.lat) - (b.lat - a.lat) * (p.lon - a.lon)
    if (abs(cross) > EPSILON) return false
    return p.lon in minOf(a.lon, b.lon)..maxOf(a.lon, b.lon) &&
        p.lat in minOf(a.lat, b.lat)..maxOf(a.lat, b.lat)
}
