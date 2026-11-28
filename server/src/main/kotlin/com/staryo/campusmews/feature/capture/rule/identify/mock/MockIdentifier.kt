package com.staryo.campusmews.feature.capture.rule.identify.mock

import com.staryo.campusmews.feature.capture.rule.identify.IdentifiedCat
import com.staryo.campusmews.feature.capture.rule.identify.Identifier
import com.staryo.campusmews.feature.common.rule.image.loadUprightImage
import com.staryo.campusmews.model.common.Box
import kotlin.math.sqrt
import kotlin.random.Random

class MockIdentifier(
    private val dim: Int = 1024,
    private val catClass: Int = 15,
) : Identifier {
    override val embeddingVersion: String = "mock"

    override fun identify(image: ByteArray): List<IdentifiedCat> {
        val photo = loadUprightImage(image)
        
        return listOf(
            IdentifiedCat(
                box = Box(0, 0, photo.width, photo.height),
                classId = catClass,
                detectorScore = 1f,
                embedding = vectorFor(image),
                embeddingVersion = embeddingVersion,
            )
        )
    }

    private fun vectorFor(image: ByteArray): FloatArray {
        val random = Random(image.contentHashCode())
        val raw = FloatArray(dim) { random.nextFloat() * 2 - 1 }
        val length = sqrt(raw.sumOf { (it * it).toDouble() }).toFloat()
        
        return FloatArray(dim) { raw[it] / length }
    }
}
