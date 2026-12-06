package com.staryo.campusmews.feature.map.presentation

import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.protocol.response.MapData
import kotlin.uuid.Uuid

internal val sampleMap =
    MapData(
        boundary = CampusBoundary.Default,
        zones = listOf(Zone(Uuid.parse("a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d"), "Labtek V", CampusBoundary.Default.shape, 3)),
    )
