package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails

class GeoJsonTest {
    private fun parse(text: String) = Json.parseToJsonElement(text)

    @Test
    fun swapsLonLatIntoGeoLocation() {
        val json = parse("""{"type":"Polygon","coordinates":[[[107.6,-6.8],[107.7,-6.8],[107.7,-6.9],[107.6,-6.8]]]}""")
        assertEquals(GeoLocation(lat = -6.8, lon = 107.6), geoJsonToPolygon(json).first())
    }

    @Test
    fun dropsRepeatedClosingPoint() {
        val json = parse("""{"type":"Polygon","coordinates":[[[0,0],[1,0],[1,1],[0,1],[0,0]]]}""")
        assertEquals(4, geoJsonToPolygon(json).size)
    }

    @Test
    fun keepsRingWithoutClosingPoint() {
        val json = parse("""{"type":"Polygon","coordinates":[[[0,0],[1,0],[1,1],[0,1]]]}""")
        assertEquals(4, geoJsonToPolygon(json).size)
    }

    @Test
    fun ignoresHoles() {
        val json =
            parse(
                """{"type":"Polygon","coordinates":[[[0,0],[4,0],[4,4],[0,4],[0,0]],[[1,1],[2,1],[2,2],[1,2],[1,1]]]}""",
            )
        val expected =
            listOf(
                GeoLocation(0.0, 0.0),
                GeoLocation(0.0, 4.0),
                GeoLocation(4.0, 4.0),
                GeoLocation(4.0, 0.0),
            )
        assertEquals(expected, geoJsonToPolygon(json))
    }

    @Test
    fun throwsOnMissingCoordinates() {
        assertFails { geoJsonToPolygon(parse("""{"type":"Polygon"}""")) }
    }
}
