package com.staryo.campusmews.feature.capture.rule.match.decide

import com.staryo.campusmews.enums.DetectionIdentityState
import kotlin.uuid.Uuid

data class MatchDecision(
    val state: DetectionIdentityState,
    val profileId: Uuid?,
    val bestScore: Double?,
)
