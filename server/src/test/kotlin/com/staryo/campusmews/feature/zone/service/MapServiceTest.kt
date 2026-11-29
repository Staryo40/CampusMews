package com.staryo.campusmews.feature.zone.service

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.feature.zone.repository.ZoneRepository
import org.jetbrains.exposed.v1.jdbc.Database
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class MapServiceTest {
    private lateinit var database: Database
    private lateinit var service: MapService

    @BeforeTest
    fun setUp() {
        database = TestDatabase.fresh()
        service = MapService(database, ZoneRepository())
    }

    @Test
    fun loadingZonesReplacesWhatWasThereAndKeepsIdsAndBands() {
        TestRows(database).zone("Old zone")
        val labtekId = "9c5b94b1-35ad-49bb-b118-8e8fc24abf80"
        val square = """{"type":"Polygon","coordinates":[[[107.61,-6.89],[107.62,-6.89],[107.62,-6.88],[107.61,-6.88],[107.61,-6.89]]]}"""
        
        service.loadZones("""{"type":"FeatureCollection","features":[{"type":"Feature","properties":{"id":"$labtekId","name":"Labtek V","folder":"Z3"},"geometry":$square}]}""")
        
        val zones = service.map().zones
        assertEquals(listOf(Uuid.parse(labtekId)), zones.map { it.id })
        assertEquals(3, zones.single().band)
        assertEquals(4, zones.single().shape.size)
    }

    @Test
    fun bundledZonesLoad() {
        service.loadZones(javaClass.classLoader.getResource("zones.geojson")!!.readText())
        
        assertEquals(84, service.map().zones.size)
    }
}
