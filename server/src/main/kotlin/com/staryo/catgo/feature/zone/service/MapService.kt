package com.staryo.catgo.feature.zone.service

import com.staryo.catgo.feature.zone.repository.ZoneRepository
import com.staryo.catgo.model.map.CampusBoundary
import com.staryo.catgo.protocol.response.MapData
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class MapService(
    private val database: Database,
    private val zoneRepository: ZoneRepository,
) {
    fun map(): MapData = transaction(database) {
        MapData(CampusBoundary.Default, zoneRepository.all())
    }
}
