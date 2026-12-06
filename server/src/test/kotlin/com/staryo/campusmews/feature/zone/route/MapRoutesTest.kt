package com.staryo.campusmews.feature.zone.route

import com.staryo.campusmews.db.TestDatabase
import com.staryo.campusmews.db.TestRows
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.module
import com.staryo.campusmews.plugin.TestServer
import com.staryo.campusmews.protocol.ApiJson
import com.staryo.campusmews.protocol.response.MapData
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals

class MapRoutesTest {
    @Test
    fun guestGetsTheBoundaryAndZones() =
        testApplication {
            val database = TestDatabase.fresh()
            val labtek = TestRows(database).zone("Labtek V")
            application { module(TestServer.modules(database)) }

            val response = client.get("/api/map")
            val map = ApiJson.decodeFromString<MapData>(response.bodyAsText())

            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals(CampusBoundary.Default, map.boundary)
            assertEquals(listOf(labtek to "Labtek V"), map.zones.map { it.id to it.name })
            assertEquals(
                4,
                map.zones
                    .single()
                    .shape.size,
            )
        }

    @Test
    fun mapWithoutZonesStillHasTheBoundary() =
        testApplication {
            application { module(TestServer.modules(TestDatabase.fresh())) }

            val map = ApiJson.decodeFromString<MapData>(client.get("/api/map").bodyAsText())

            assertEquals(CampusBoundary.Default, map.boundary)
            assertEquals(emptyList(), map.zones)
        }
}
