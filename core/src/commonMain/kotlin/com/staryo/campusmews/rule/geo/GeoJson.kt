package com.staryo.campusmews.rule.geo

import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

fun geoJsonToPolygon(json: JsonElement): List<GeoLocation> {
    val ring = json.jsonObject["coordinates"]!!.jsonArray[0].jsonArray
    val points =
        ring.map {
            val p = it.jsonArray
            GeoLocation(lat = p[1].jsonPrimitive.double, lon = p[0].jsonPrimitive.double)
        }
    return if (points.size > 1 && points.first() == points.last()) points.dropLast(1) else points
}
