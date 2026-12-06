package com.staryo.campusmews.feature.sample.rule

import com.staryo.campusmews.feature.capture.rule.identify.mock.MockCat
import com.staryo.campusmews.model.common.Box
import kotlin.math.sqrt

fun mockCatsOf(
    photos: List<DemoPhoto>,
    dim: Int,
): Map<String, List<MockCat>> =
    photos.associate { photo ->
        photo.sha256 to photo.cats.map { MockCat(Box(it.box[0], it.box[1], it.box[2], it.box[3]), vectorOf(it, dim)) }
    }

private fun vectorOf(
    cat: DemoCat,
    dim: Int,
): FloatArray {
    val own = sampleCatVector(cat.cat, dim)
    val looksLike = cat.looksLike ?: return own
    val target = sampleCatVector(looksLike.cat, dim)
    // the part of the cat's own vector at a right angle to the target, so the cosine to the target is exactly the similarity
    val overlap = own.indices.sumOf { own[it].toDouble() * target[it] }
    val side = DoubleArray(dim) { own[it] - overlap * target[it] }
    val sideLength = sqrt(side.sumOf { it * it })
    val s = looksLike.similarity

    return FloatArray(dim) { (s * target[it] + sqrt(1 - s * s) * side[it] / sideLength).toFloat() }
}
