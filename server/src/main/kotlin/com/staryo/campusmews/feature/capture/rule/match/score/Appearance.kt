package com.staryo.campusmews.feature.capture.rule.match.score

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sqrt

fun appearance(
    query: FloatArray,
    vectors: List<FloatArray>,
    aggregation: MatchAggregation,
    softMaxT: Double,
): Double =
    when (aggregation) {
        MatchAggregation.MAX -> vectors.maxOf { dot(query, it) }
        MatchAggregation.MEAN -> meanCosine(query, vectors)
        MatchAggregation.SOFT_MAX -> softMax(vectors.map { dot(query, it) }, softMaxT)
    }

private fun meanCosine(
    query: FloatArray,
    vectors: List<FloatArray>,
): Double {
    val mean = DoubleArray(query.size) { i -> vectors.sumOf { it[i].toDouble() } / vectors.size }
    val length = sqrt(mean.sumOf { it * it })

    return query.indices.sumOf { query[it] * mean[it] } / length
}

// The largest similarity is taken out before exp and added back, so exp never overflows
private fun softMax(
    similarities: List<Double>,
    t: Double,
): Double {
    val largest = similarities.max()

    return largest + t * ln(similarities.sumOf { exp((it - largest) / t) } / similarities.size)
}

private fun dot(
    a: FloatArray,
    b: FloatArray,
): Double = a.indices.sumOf { a[it].toDouble() * b[it] }
