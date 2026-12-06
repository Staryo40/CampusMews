package com.staryo.campusmews.feature.capture.rule.reveal

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.model.capture.RevealTier

fun revealTierOf(state: DetectionIdentityState): RevealTier =
    when (state) {
        DetectionIdentityState.MATCHED, DetectionIdentityState.CONFIRMED -> RevealTier.MATCHED
        DetectionIdentityState.SUSPECTED -> RevealTier.SUSPECTED
        DetectionIdentityState.WILD -> RevealTier.NEW
    }
