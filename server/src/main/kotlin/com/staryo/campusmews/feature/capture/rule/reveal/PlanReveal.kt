package com.staryo.campusmews.feature.capture.rule.reveal

import com.staryo.campusmews.enums.DetectionIdentityState

fun planReveal(outcomes: List<DetectionOutcome>): RevealPlan? {
    val ranked =
        outcomes.sortedWith(
            compareBy<DetectionOutcome> { tierRank(it.decision.state) }.thenByDescending {
                if (isWild(it)) {
                    it.detectorScore.toDouble()
                } else {
                    it.decision.bestScore
                        ?: 0.0
                }
            },
        )
    val main = ranked.firstOrNull() ?: return null
    val others = ranked.drop(1)

    return RevealPlan(
        main = main,
        shown = others.filterNot { isWild(it) },
        hidden = others.filter { isWild(it) },
    )
}

private fun tierRank(state: DetectionIdentityState): Int =
    when (state) {
        DetectionIdentityState.MATCHED, DetectionIdentityState.CONFIRMED -> 0
        DetectionIdentityState.SUSPECTED -> 1
        DetectionIdentityState.WILD -> 2
    }

private fun isWild(outcome: DetectionOutcome): Boolean = outcome.decision.state == DetectionIdentityState.WILD
