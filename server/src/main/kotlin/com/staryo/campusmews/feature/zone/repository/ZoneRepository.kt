package com.staryo.campusmews.feature.zone.repository

import com.staryo.campusmews.db.table.Zones
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.rule.geo.geoJsonToPolygon
import org.jetbrains.exposed.v1.jdbc.selectAll

class ZoneRepository {
    fun all(): List<Zone> = Zones.selectAll().map {
        Zone(id = it[Zones.id], name = it[Zones.name], shape = geoJsonToPolygon(it[Zones.shape]))
    }
}
