package com.staryo.catgo.feature.map.api

import com.staryo.catgo.common.network.RecordingEngine
import com.staryo.catgo.model.common.GeoLocation
import com.staryo.catgo.model.map.CampusBoundary
import com.staryo.catgo.model.map.Zone
import com.staryo.catgo.protocol.ApiJson
import com.staryo.catgo.protocol.response.MapData
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class MapApiTest {
    @Test
    fun mapGetsTheBoundaryAndZones() = runTest {
        val zone = Zone(
            id = Uuid.parse("9c5b94b1-35ad-49bb-b118-8e8fc24abf80"),
            name = "Labtek V",
            shape = listOf(GeoLocation(-6.890, 107.610), GeoLocation(-6.890, 107.611), GeoLocation(-6.891, 107.611)),
        )
        val map = MapData(CampusBoundary.Default, listOf(zone))
        val recording = RecordingEngine(ApiJson.encodeToString(map))

        val result = MapApi(recording.client()).map()

        assertEquals(HttpMethod.Get, recording.request.method)
        assertEquals("/api/map", recording.request.url.encodedPath)
        assertEquals(map, result)
    }
}
