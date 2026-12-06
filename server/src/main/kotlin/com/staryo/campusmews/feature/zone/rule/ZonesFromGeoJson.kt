package com.staryo.campusmews.feature.zone.rule

import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.rule.geo.geoJsonToPolygon
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.uuid.Uuid

private const val CAMPUS_KIND = "campus"
private const val BAND_PREFIX = "Z"

fun zonesFromGeoJson(text: String): List<Zone> =
    Json
        .parseToJsonElement(text)
        .jsonObject
        .getValue("features")
        .jsonArray
        .map { it.jsonObject }
        .filter {
            it
                .getValue("properties")
                .jsonObject["kind"]
                ?.jsonPrimitive
                ?.content != CAMPUS_KIND
        }.map { feature ->
            val properties = feature.getValue("properties").jsonObject

            Zone(
                id = Uuid.parse(properties.getValue("id").jsonPrimitive.content),
                name = properties.getValue("name").jsonPrimitive.content,
                shape = geoJsonToPolygon(feature.getValue("geometry")),
                band =
                    properties["folder"]
                        ?.jsonPrimitive
                        ?.content
                        ?.removePrefix(BAND_PREFIX)
                        ?.toIntOrNull(),
            )
        }
