package com.staryo.campusmews.feature.zone.service

import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import com.staryo.campusmews.feature.zone.rule.zonesFromGeoJson
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.protocol.response.MapData
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class MapService(
    private val database: Database,
    private val zoneRepository: ZoneRepository,
) {
    fun map(): MapData =
        transaction(database) {
            MapData(CampusBoundary.Default, zoneRepository.all())
        }

    fun loadZones(geoJson: String) =
        transaction(database) {
            zoneRepository.replaceAll(zonesFromGeoJson(geoJson))
        }
}
