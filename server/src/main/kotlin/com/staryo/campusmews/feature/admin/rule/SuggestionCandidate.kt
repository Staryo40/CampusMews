package com.staryo.campusmews.feature.admin.rule

import com.staryo.campusmews.feature.capture.rule.match.rank.ProfileScore

data class SuggestionCandidate(
    val score: ProfileScore,
    val sightings: Int,
)
