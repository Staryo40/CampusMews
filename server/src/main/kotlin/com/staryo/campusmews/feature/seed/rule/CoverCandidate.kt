package com.staryo.campusmews.feature.seed.rule

import com.staryo.campusmews.model.common.Box

data class CoverCandidate(
    val path: String,
    val box: Box,
    val width: Int,
    val height: Int,
)

// the picked photo when it was seeded, else the one where the cat fills most of the frame
fun coverOf(
    candidates: List<CoverCandidate>,
    picked: String?,
): CoverCandidate? = candidates.firstOrNull { it.path == picked } ?: candidates.maxByOrNull { share(it) }

private fun share(candidate: CoverCandidate): Double {
    val (x1, y1, x2, y2) = candidate.box

    return (x2 - x1).toDouble() * (y2 - y1) / (candidate.width.toDouble() * candidate.height)
}
