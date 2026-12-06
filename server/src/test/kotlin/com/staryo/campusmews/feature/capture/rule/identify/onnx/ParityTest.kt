package com.staryo.campusmews.feature.capture.rule.identify.onnx

import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.capture.rule.identify.IdentifierSettings
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.float
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assume.assumeTrue
import java.nio.file.Path
import javax.imageio.ImageIO
import kotlin.io.path.exists
import kotlin.io.path.readBytes
import kotlin.io.path.readText
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertTrue

private const val MAX_BOX_DISTANCE = 2
private const val MIN_COSINE = 0.999f

// Runs only when ITBCATPROJECT_ARTIFACT_DIR and ITBCATPROJECT_PARITY_REFERENCE are set; ITBCATPROJECT_DATA_DIR adds a JPEG-decoder report
class ParityTest {
    private val artifactDir = System.getenv("ITBCATPROJECT_ARTIFACT_DIR")?.let { Path.of(it) }
    private val referenceFile = System.getenv("ITBCATPROJECT_PARITY_REFERENCE")?.let { Path.of(it) }
    private val dataDir = System.getenv("ITBCATPROJECT_DATA_DIR")?.let { Path.of(it) }

    @Test
    fun kotlinPipelineMatchesReferenceOnSamePixels() {
        assumeTrue(artifactDir?.exists() == true && referenceFile?.exists() == true)
        val photos =
            Json
                .parseToJsonElement(referenceFile!!.readText())
                .jsonObject["photos"]!!
                .jsonArray
                .map { it.jsonObject }
        val pixelsDir = referenceFile.parent.resolve("pixels")

        createIdentifier(artifactDir!!).use { identifier ->
            val pixels = compare(identifier, photos) { pixelsDir.resolve(it["pixels"]!!.jsonPrimitive.content) }
            println("parity, same pixels: ${pixels.summary()}")
            if (dataDir?.exists() == true) {
                val jpeg = compare(identifier, photos) { dataDir.resolve(it["path"]!!.jsonPrimitive.content) }
                println("parity, JPEG decoded by Java: ${jpeg.summary()}")
            }
            assertTrue(pixels.failures.isEmpty(), pixels.failures.joinToString("\n"))
        }
    }

    private class Comparison(
        val similarities: List<Float>,
        val failures: List<String>,
    ) {
        fun summary() =
            "${similarities.size} cats, cosine min ${similarities.minOrNull()} " +
                "mean ${similarities.average()}, ${failures.size} failures"
    }

    private fun createIdentifier(artifact: Path): OnnxIdentifier {
        val current = Json.parseToJsonElement(artifact.resolve("MANIFEST.json").readText()).jsonObject["current"]!!.jsonObject
        val settings = IdentifierSettings.read(artifact.resolve(entry(current, "settings")).resolve("settings.json"))
        return OnnxIdentifier(artifact.resolve(entry(current, "detector")), artifact.resolve(entry(current, "embedder")), settings)
    }

    private fun compare(
        identifier: Identifier,
        photos: List<JsonObject>,
        file: (JsonObject) -> Path,
    ): Comparison {
        val similarities = mutableListOf<Float>()
        val failures = mutableListOf<String>()
        for (photo in photos) {
            val name = photo["path"]!!.jsonPrimitive.content
            val bytes = file(photo).readBytes()
            val cats = identifier.identify(bytes)
            val image = ImageIO.read(bytes.inputStream())
            val refBoxes =
                photo["boxes"]!!.jsonArray.map { box ->
                    box.jsonObject["xyxyn"]!!.jsonArray.mapIndexed { i, v ->
                        (v.jsonPrimitive.float * if (i % 2 == 0) image.width else image.height).roundToInt()
                    }
                }
            val refVectors = photo["vectors"]!!.jsonArray.map { v -> v.jsonArray.map { it.jsonPrimitive.float }.toFloatArray() }

            if (refBoxes.size != cats.size) {
                failures += "$name: ${cats.size} cats counted, reference ${refBoxes.size}"
                continue
            }
            for ((refBox, refVector) in refBoxes.zip(refVectors)) {
                val cat = cats.minBy { boxDistance(corners(it), refBox) }
                val distance = boxDistance(corners(cat), refBox)
                val similarity = cosine(cat.embedding, refVector)
                similarities += similarity
                if (distance > MAX_BOX_DISTANCE) failures += "$name: box off by $distance px"
                if (similarity < MIN_COSINE) failures += "$name: cosine $similarity"
            }
        }
        return Comparison(similarities, failures)
    }

    private fun entry(
        current: JsonObject,
        key: String,
    ) = current[key]!!.jsonPrimitive.content

    private fun corners(cat: IdentifiedCat) = listOf(cat.box.x1, cat.box.y1, cat.box.x2, cat.box.y2)

    private fun boxDistance(
        a: List<Int>,
        b: List<Int>,
    ): Int = a.zip(b).maxOf { (x, y) -> abs(x - y) }

    private fun cosine(
        a: FloatArray,
        b: FloatArray,
    ): Float {
        var dot = 0.0
        var na = 0.0
        var nb = 0.0
        for (i in a.indices) {
            dot += a[i] * b[i]
            na += a[i] * a[i]
            nb += b[i] * b[i]
        }
        return (dot / (sqrt(na) * sqrt(nb))).toFloat()
    }
}
