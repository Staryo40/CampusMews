package com.staryo.campusmews.feature.zone.repository

import com.staryo.campusmews.db.table.Zones
import com.staryo.campusmews.model.common.GeoLocation
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.rule.geo.geoJsonToPolygon
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import org.jetbrains.exposed.v1.jdbc.batchInsert
import org.jetbrains.exposed.v1.jdbc.deleteAll
import org.jetbrains.exposed.v1.jdbc.selectAll

class ZoneRepository {
    fun all(): List<Zone> =
        Zones.selectAll().map {
            Zone(id = it[Zones.id], name = it[Zones.name], shape = geoJsonToPolygon(it[Zones.shape]), band = it[Zones.band])
        }

    fun replaceAll(zones: List<Zone>) {
        Zones.deleteAll()
        Zones.batchInsert(zones) { zone ->
            this[Zones.id] = zone.id
            this[Zones.name] = zone.name
            this[Zones.shape] = polygonJson(zone.shape)
            this[Zones.band] = zone.band
        }
    }
}

private fun polygonJson(shape: List<GeoLocation>): JsonElement =
    buildJsonObject {
        put("type", "Polygon")
        putJsonArray("coordinates") {
            addJsonArray {
                (shape + shape.first()).forEach { point ->
                    addJsonArray {
                        add(point.lon)
                        add(point.lat)
                    }
                }
            }
        }
    }
