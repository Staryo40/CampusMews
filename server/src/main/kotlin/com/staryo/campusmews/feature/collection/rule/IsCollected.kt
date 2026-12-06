package com.staryo.campusmews.feature.collection.rule

import com.staryo.campusmews.enums.DetectionIdentityState

fun isCollected(
    state: DetectionIdentityState,
    isRevealed: Boolean,
): Boolean =
    when (state) {
        DetectionIdentityState.MATCHED, DetectionIdentityState.SUSPECTED, DetectionIdentityState.CONFIRMED -> true
        DetectionIdentityState.WILD -> isRevealed
    }
