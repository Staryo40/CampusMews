package com.staryo.campusmews.feature.capture.rule.match.decide

import com.staryo.campusmews.enums.DetectionIdentityState
import com.staryo.campusmews.feature.capture.rule.match.MatchSettings
import com.staryo.campusmews.feature.capture.rule.match.rank.ProfileScore
import kotlin.uuid.Uuid

fun decideEach(
    rankings: List<List<ProfileScore>>,
    settings: MatchSettings,
): List<MatchDecision> {
    val decided = arrayOfNulls<MatchDecision>(rankings.size)
    val taken = mutableSetOf<Uuid>()
    val candidates =
        rankings
            .flatMapIndexed { box, ranking -> ranking.map { box to it } }
            .sortedByDescending { (_, candidate) -> candidate.score }

    for ((box, candidate) in candidates) {
        if (decided[box] != null || candidate.profileId in taken) continue
        val decision = decide(listOf(candidate), settings)
        val profileId = decision.profileId ?: break
        decided[box] = decision
        taken += profileId
    }

    return rankings.mapIndexed { box, ranking ->
        decided[box] ?: MatchDecision(DetectionIdentityState.WILD, null, ranking.firstOrNull()?.score)
    }
}
