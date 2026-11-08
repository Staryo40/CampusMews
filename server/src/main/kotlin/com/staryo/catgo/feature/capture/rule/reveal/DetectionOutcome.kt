package com.staryo.catgo.feature.capture.rule.reveal

import com.staryo.catgo.feature.capture.rule.match.decide.MatchDecision
import com.staryo.catgo.model.common.Box

data class DetectionOutcome(
    val box: Box,
    val detectorScore: Float,
    val decision: MatchDecision,
)
