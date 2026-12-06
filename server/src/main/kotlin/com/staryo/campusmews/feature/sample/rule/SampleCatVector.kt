package com.staryo.campusmews.feature.sample.rule

import kotlin.math.sqrt
import kotlin.random.Random

// a fixed unit vector per cat key, so every photo of a sample cat looks like the same cat to the mock identifier
fun sampleCatVector(
    catKey: String,
    dim: Int,
): FloatArray {
    val random = Random(catKey.hashCode())
    val raw = FloatArray(dim) { random.nextFloat() * 2 - 1 }
    val length = sqrt(raw.sumOf { (it * it).toDouble() }).toFloat()

    return FloatArray(dim) { raw[it] / length }
}
