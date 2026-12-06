package com.staryo.campusmews.feature.capture.rule.identify

import com.staryo.campusmews.model.detection.DetectionSettings
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Path
import kotlin.io.path.readText

data class IdentifierSettings(
    val detection: DetectionSettings,
    val cropMargin: Float,
) {
    companion object {
        fun read(settingsFile: Path): IdentifierSettings {
            val json = Json.parseToJsonElement(settingsFile.readText()).jsonObject
            val detect = json["detect"]!!.jsonObject
            val count = json["count"]!!.jsonObject
            val crop = json["crop"]!!.jsonObject

            return IdentifierSettings(
                detection =
                    DetectionSettings(
                        detectConf = detect["conf"]!!.jsonPrimitive.float,
                        catClass = detect["cat_class"]!!.jsonPrimitive.int,
                        rescueClasses = detect["rescue_classes"]!!.jsonArray.map { it.jsonPrimitive.int }.toSet(),
                        partContain = count["part_contain"]!!.jsonPrimitive.float,
                        relConf = count["rel_conf"]!!.jsonPrimitive.float,
                    ),
                cropMargin = crop["margin"]!!.jsonPrimitive.float,
            )
        }
    }
}
