package com.staryo.catgo.feature.capture.match.score

interface ScoreFormula {
    fun score(appearance: Double, distanceM: Double): Double
}
