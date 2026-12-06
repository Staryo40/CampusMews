package com.staryo.campusmews.feature.capture.rule.match.score

class FloorPenaltyFormula(
    private val floorM: Double,
    private val weightPer100m: Double,
) : ScoreFormula {
    override fun score(
        appearance: Double,
        distanceM: Double,
    ): Double = appearance - weightPer100m * maxOf(0.0, distanceM - floorM) / 100
}
