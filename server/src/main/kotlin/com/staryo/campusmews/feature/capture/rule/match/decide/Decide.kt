package com.staryo.campusmews.feature.capture.rule.match.decide

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.rule.match.MatchSettings
import com.staryo.campusmews.feature.capture.rule.match.rank.ProfileScore

fun decide(
    ranking: List<ProfileScore>,
    settings: MatchSettings,
): MatchDecision {
    val best = ranking.firstOrNull() ?: return MatchDecision(DetectionIdentityState.WILD, null, null)
    val strict = settings.thresholds.getValue(settings.aggregation)
    val ask = settings.askThresholds.getValue(settings.aggregation)

    return when {
        best.score >= strict -> MatchDecision(DetectionIdentityState.MATCHED, best.profileId, best.score)
        best.score >= ask -> MatchDecision(DetectionIdentityState.SUSPECTED, best.profileId, best.score)
        else -> MatchDecision(DetectionIdentityState.WILD, null, best.score)
    }
}
