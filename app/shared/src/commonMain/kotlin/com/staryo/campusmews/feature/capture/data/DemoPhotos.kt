package com.staryo.campusmews.feature.capture.data

import campusmews.app.shared.generated.resources.Res
import com.staryo.campusmews.model.common.GeoLocation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val DEMO_FOLDER = "files/demo"

// a bundled photo for trying the capture loop anywhere; it's sent unchanged with the place it was taken
class DemoPhoto(
    val bytes: ByteArray,
    val location: GeoLocation,
)

suspend fun loadDemoPhotos(): List<DemoPhoto> {
    val entries = Json.parseToJsonElement(Res.readBytes("$DEMO_FOLDER/demo.json").decodeToString()).jsonArray
    
    return entries.map { entry ->
        val fields = entry.jsonObject
        DemoPhoto(
            Res.readBytes("$DEMO_FOLDER/${fields.getValue("file").jsonPrimitive.content}"),
            GeoLocation(fields.getValue("lat").jsonPrimitive.double, fields.getValue("lon").jsonPrimitive.double),
        )
    }
}
