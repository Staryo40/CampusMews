package com.staryo.catgo.feature.capture.rule.match.decide

import com.staryo.catgo.enums.DetectionIdentityState
import kotlin.uuid.Uuid

data class MatchDecision(
    val state: DetectionIdentityState,
    val profileId: Uuid?,
    val bestScore: Double?,
)
