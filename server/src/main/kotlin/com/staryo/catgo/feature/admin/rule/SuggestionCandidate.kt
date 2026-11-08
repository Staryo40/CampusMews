package com.staryo.catgo.feature.admin.rule

import com.staryo.catgo.feature.capture.rule.match.rank.ProfileScore

data class SuggestionCandidate(
    val score: ProfileScore,
    val sightings: Int,
)
