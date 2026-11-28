package com.staryo.campusmews.feature.capture.rule.match.score

import kotlin.test.Test
import kotlin.test.assertEquals

class FloorPenaltyFormulaTest {
    private val formula = FloorPenaltyFormula(floorM = 30.0, weightPer100m = 0.1)

    @Test
    fun noPenaltyWithinFloor() {
        assertEquals(0.9, formula.score(0.9, 10.0), 1e-9)
    }

    @Test
    fun noPenaltyExactlyAtFloor() {
        assertEquals(0.9, formula.score(0.9, 30.0), 1e-9)
    }

    @Test
    fun penaltyGrowsPerHundredMetresBeyondFloor() {
        assertEquals(0.8, formula.score(0.9, 130.0), 1e-9)
    }
}
