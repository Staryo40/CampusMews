package com.staryo.catgo.feature.zone.repository

import com.staryo.catgo.db.table.Zones
import com.staryo.catgo.model.map.Zone
import com.staryo.catgo.rule.geo.geoJsonToPolygon
import org.jetbrains.exposed.v1.jdbc.selectAll

class ZoneRepository {
    fun all(): List<Zone> = Zones.selectAll().map {
        Zone(id = it[Zones.id], name = it[Zones.name], shape = geoJsonToPolygon(it[Zones.shape]))
    }
}
