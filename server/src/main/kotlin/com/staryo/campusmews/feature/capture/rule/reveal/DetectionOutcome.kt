package com.staryo.campusmews.feature.capture.rule.reveal

import com.staryo.campusmews.feature.capture.rule.match.decide.MatchDecision
import com.staryo.campusmews.model.common.Box

data class DetectionOutcome(
    val box: Box,
    val detectorScore: Float,
    val decision: MatchDecision,
)
