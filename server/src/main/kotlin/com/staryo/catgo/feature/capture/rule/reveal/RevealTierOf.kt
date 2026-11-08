package com.staryo.catgo.feature.capture.rule.reveal

import com.staryo.catgo.enums.DetectionIdentityState
import com.staryo.catgo.model.capture.RevealTier

fun revealTierOf(state: DetectionIdentityState): RevealTier = when (state) {
    DetectionIdentityState.MATCHED, DetectionIdentityState.CONFIRMED -> RevealTier.MATCHED
    DetectionIdentityState.SUSPECTED -> RevealTier.SUSPECTED
    DetectionIdentityState.WILD -> RevealTier.NEW
}
