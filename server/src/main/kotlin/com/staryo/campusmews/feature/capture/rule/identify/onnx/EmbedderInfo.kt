package com.staryo.campusmews.feature.capture.rule.identify.onnx

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Path
import kotlin.io.path.readText

data class EmbedderInfo(
    val name: String,
    val inputName: String,
    val size: Int,
    val mean: FloatArray,
    val std: FloatArray,
    val dim: Int,
) {
    companion object {
        fun read(folder: Path): EmbedderInfo {
            val json = Json.parseToJsonElement(folder.resolve("model.json").readText()).jsonObject
            val input = json["input"]!!.jsonObject
            
            return EmbedderInfo(
                name = json["name"]!!.jsonPrimitive.content,
                inputName = input["name"]!!.jsonPrimitive.content,
                size = input["shape"]!!.jsonArray[2].jsonPrimitive.int,
                mean = input["mean"]!!.jsonArray.map { it.jsonPrimitive.float }.toFloatArray(),
                std = input["std"]!!.jsonArray.map { it.jsonPrimitive.float }.toFloatArray(),
                dim = json["dim"]!!.jsonPrimitive.int,
            )
        }
    }
}
