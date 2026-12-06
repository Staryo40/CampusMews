package com.staryo.campusmews.feature.capture.rule.match

import com.staryo.campusmews.feature.capture.rule.match.score.MatchAggregation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Path
import kotlin.io.path.readText

data class MatchSettings(
    val aggregation: MatchAggregation,
    val softMaxT: Double,
    val locationFloorM: Double,
    val locationWeightPer100m: Double,
    val thresholds: Map<MatchAggregation, Double>,
    val askThresholds: Map<MatchAggregation, Double>,
    val topK: Int,
) {
    companion object {
        fun read(settingsFile: Path): MatchSettings = parse(settingsFile.readText())

        fun parse(settingsJson: String): MatchSettings {
            val json = Json.parseToJsonElement(settingsJson).jsonObject
            val match = json["match"]!!.jsonObject
            val decide = json["decide"]!!.jsonObject

            return MatchSettings(
                aggregation = aggregationOf(match["aggregation"]!!.jsonPrimitive.content),
                softMaxT = match["soft_max_t"]!!.jsonPrimitive.double,
                locationFloorM = match["location_floor_m"]!!.jsonPrimitive.double,
                locationWeightPer100m = match["location_weight_per_100m"]!!.jsonPrimitive.double,
                thresholds = thresholdsOf(decide["thresholds"]!!.jsonObject),
                askThresholds = thresholdsOf(decide["ask_thresholds"]!!.jsonObject),
                topK = match["top_k"]!!.jsonPrimitive.int,
            )
        }

        private fun aggregationOf(name: String) = MatchAggregation.valueOf(name.uppercase())

        private fun thresholdsOf(json: JsonObject) =
            json.entries.associate { (name, value) ->
                aggregationOf(name) to
                    value.jsonPrimitive.double
            }
    }
}
