package com.staryo.campusmews.feature.capture.rule.identify.onnx

import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.capture.rule.identify.IdentifierSettings
import com.staryo.campusmews.feature.capture.rule.image.cropAndResize
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.rule.detection.acceptDetections
import com.staryo.campusmews.rule.detection.countDetections
import com.staryo.campusmews.rule.detection.cropBox
import com.staryo.campusmews.rule.detection.decodeDetections
import java.nio.file.Path

class OnnxIdentifier(
    detectorFolder: Path,
    embedderFolder: Path,
    private val settings: IdentifierSettings,
) : Identifier,
    AutoCloseable {
    private val detectorInfo = DetectorInfo.read(detectorFolder)
    private val embedderInfo = EmbedderInfo.read(embedderFolder)
    private val detector = OnnxModel(detectorFolder.resolve("model.onnx"))
    private val embedder = OnnxModel(embedderFolder.resolve("model.onnx"))

    override val embeddingVersion: String = embedderInfo.name

    override fun identify(image: ByteArray): List<IdentifiedCat> {
        val photo = loadUprightImage(image)
        val detected =
            detector.run(
                detectorInfo.inputName,
                detectorInput(photo, detectorInfo),
                longArrayOf(1, 3, detectorInfo.height.toLong(), detectorInfo.width.toLong()),
            )
        val candidates =
            decodeDetections(
                detected.getValue("logits"),
                detected.getValue("pred_boxes"),
                detectorInfo.numClasses,
                detectorInfo.topK,
            )
        val counted = countDetections(acceptDetections(candidates, settings.detection), settings.detection)

        if (counted.isEmpty()) return emptyList()

        val boxes = counted.map { cropBox(it, photo.width, photo.height, settings.cropMargin) }
        val crops = boxes.map { cropAndResize(photo, it, embedderInfo.size) }
        val size = embedderInfo.size.toLong()
        val vectors =
            embedder
                .run(
                    embedderInfo.inputName,
                    embedderInput(crops, embedderInfo),
                    longArrayOf(crops.size.toLong(), 3, size, size),
                ).getValue("embedding")

        val dim = embedderInfo.dim

        return counted.indices.map { i ->
            IdentifiedCat(
                box = boxes[i],
                classId = counted[i].classId,
                detectorScore = counted[i].score,
                embedding = vectors.copyOfRange(i * dim, (i + 1) * dim),
                embeddingVersion = embeddingVersion,
            )
        }
    }

    override fun close() {
        detector.close()
        embedder.close()
    }
}
