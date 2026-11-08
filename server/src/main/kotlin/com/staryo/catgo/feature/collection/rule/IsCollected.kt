package com.staryo.catgo.feature.collection.rule

import com.staryo.catgo.enums.DetectionIdentityState

fun isCollected(state: DetectionIdentityState, isRevealed: Boolean): Boolean = when (state) {
    DetectionIdentityState.MATCHED, DetectionIdentityState.SUSPECTED, DetectionIdentityState.CONFIRMED -> true
    DetectionIdentityState.WILD -> isRevealed
}
