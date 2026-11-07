package com.staryo.catgo.feature.capture.match.score

class FloorPenaltyFormula(
    private val floorM: Double,
    private val weightPer100m: Double,
) : ScoreFormula {
    override fun score(appearance: Double, distanceM: Double): Double {
        return appearance - weightPer100m * maxOf(0.0, distanceM - floorM) / 100
    }
}
