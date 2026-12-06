package com.staryo.campusmews.feature.zone.rule

import com.staryo.campusmews.model.common.GeoLocation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class ZonesFromGeoJsonTest {
    private val labtekId = "9c5b94b1-35ad-49bb-b118-8e8fc24abf80"
    private val square =
        """{"type":"Polygon","coordinates":[[[107.61,-6.89],[107.62,-6.89],[107.62,-6.88],[107.61,-6.88],[107.61,-6.89]]]}"""
    private val text = """{"type":"FeatureCollection","features":[
        {"type":"Feature","properties":{"id":"2792429e-881c-46d6-8868-1bd0fd081b7e","name":"ITB campus","kind":"campus"},"geometry":$square},
        {"type":"Feature","properties":{"id":"$labtekId","name":"Labtek V","folder":"Z3"},"geometry":$square},
        {"type":"Feature","properties":{"id":"0f1e2d3c-4b5a-4968-8776-655443322110","name":"Lab Doping"},"geometry":$square}
    ]}"""

    @Test
    fun campusOutlineIsNotAZone() {
        assertEquals(listOf("Labtek V", "Lab Doping"), zonesFromGeoJson(text).map { it.name })
    }

    @Test
    fun keepsTheIdTheBandAndAnOpenRing() {
        val labtek = zonesFromGeoJson(text).first()

        assertEquals(Uuid.parse(labtekId), labtek.id)
        assertEquals(3, labtek.band)
        assertEquals(4, labtek.shape.size)
        assertEquals(GeoLocation(-6.89, 107.61), labtek.shape.first())
    }

    @Test
    fun zoneWithoutAFolderHasNoBand() {
        assertNull(zonesFromGeoJson(text).last().band)
    }
}
