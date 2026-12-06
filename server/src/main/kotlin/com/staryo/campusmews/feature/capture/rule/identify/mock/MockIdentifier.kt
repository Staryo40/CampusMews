package com.staryo.campusmews.feature.capture.rule.identify.mock

import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.model.common.Box
import java.security.MessageDigest
import kotlin.math.sqrt
import kotlin.random.Random

class MockIdentifier(
    private val dim: Int = 1024,
    private val catClass: Int = 15,
    private val knownPhotos: Map<String, List<MockCat>> = emptyMap(),
) : Identifier {
    override val embeddingVersion: String = "mock"

    override fun identify(image: ByteArray): List<IdentifiedCat> {
        knownPhotos[sha256Of(image)]?.let { known -> return known.map { identifiedCat(it.box, it.embedding) } }
        val photo = loadUprightImage(image)

        return listOf(identifiedCat(Box(0, 0, photo.width, photo.height), vectorFor(image)))
    }

    private fun identifiedCat(
        box: Box,
        embedding: FloatArray,
    ) = IdentifiedCat(
        box = box,
        classId = catClass,
        detectorScore = 1f,
        embedding = embedding,
        embeddingVersion = embeddingVersion,
    )

    private fun sha256Of(image: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(image).toHexString()

    private fun vectorFor(image: ByteArray): FloatArray {
        val random = Random(image.contentHashCode())
        val raw = FloatArray(dim) { random.nextFloat() * 2 - 1 }
        val length = sqrt(raw.sumOf { (it * it).toDouble() }).toFloat()

        return FloatArray(dim) { raw[it] / length }
    }
}
