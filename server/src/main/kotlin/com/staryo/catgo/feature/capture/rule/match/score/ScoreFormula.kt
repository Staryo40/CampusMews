package com.staryo.catgo.feature.capture.rule.match.score

interface ScoreFormula {
    fun score(appearance: Double, distanceM: Double): Double
}
