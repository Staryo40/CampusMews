package com.staryo.campusmews.feature.capture.rule.identify.onnx

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Path
import kotlin.io.path.readText

data class DetectorInfo(
    val name: String,
    val inputName: String,
    val width: Int,
    val height: Int,
    val numClasses: Int,
    val topK: Int,
) {
    companion object {
        fun read(folder: Path): DetectorInfo {
            val json = Json.parseToJsonElement(folder.resolve("model.json").readText()).jsonObject
            val input = json["input"]!!.jsonObject

            return DetectorInfo(
                name = json["name"]!!.jsonPrimitive.content,
                inputName = input["name"]!!.jsonPrimitive.content,
                width = input["width"]!!.jsonPrimitive.int,
                height = input["height"]!!.jsonPrimitive.int,
                numClasses =
                    json["outputs"]!!
                        .jsonObject["logits"]!!
                        .jsonObject["shape"]!!
                        .jsonArray[2]
                        .jsonPrimitive.int,
                topK = json["decode"]!!.jsonObject["top_k"]!!.jsonPrimitive.int,
            )
        }
    }
}
