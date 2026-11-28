package com.staryo.campusmews.feature.capture.rule.reveal

data class RevealPlan(
    val main: DetectionOutcome,
    val shown: List<DetectionOutcome>,
    val hidden: List<DetectionOutcome>,
) {
    val catCount: Int get() = 1 + shown.size
}
