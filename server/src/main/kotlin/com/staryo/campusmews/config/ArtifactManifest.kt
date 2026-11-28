package com.staryo.campusmews.config

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Path
import kotlin.io.path.readText

data class ArtifactManifest(
    val detectorDir: Path,
    val embedderDir: Path,
    val settingsFile: Path,
) {
    companion object {
        fun read(artifactDir: Path): ArtifactManifest {
            val current = Json.parseToJsonElement(artifactDir.resolve("MANIFEST.json").readText()).jsonObject["current"]!!.jsonObject
            
            return ArtifactManifest(
                detectorDir = artifactDir.resolve(current["detector"]!!.jsonPrimitive.content),
                embedderDir = artifactDir.resolve(current["embedder"]!!.jsonPrimitive.content),
                settingsFile = artifactDir.resolve(current["settings"]!!.jsonPrimitive.content).resolve("settings.json"),
            )
        }
    }
}
