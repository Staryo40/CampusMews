package com.staryo.campusmews.rule.detection

import com.staryo.campusmews.model.detection.Detection
import com.staryo.campusmews.model.detection.DetectionSettings

internal object DetectionFixtures {
    const val CAT = 15
    const val DOG = 16
    const val BEAR = 21
    const val BIRD = 14

    val settings =
        DetectionSettings(
            detectConf = 0.25f,
            catClass = CAT,
            rescueClasses = (16..23).toSet() + 77,
            partContain = 0.5f,
            relConf = 0.5f,
        )

    fun detection(
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        classId: Int = CAT,
        score: Float = 0.9f,
    ) = Detection(x1, y1, x2, y2, classId, score)
}
