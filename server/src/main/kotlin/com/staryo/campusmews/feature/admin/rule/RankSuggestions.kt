package com.staryo.campusmews.feature.admin.rule

fun rankSuggestions(
    candidates: List<SuggestionCandidate>,
    band: Double,
): List<SuggestionCandidate> {
    val best = candidates.maxOfOrNull { it.score.score } ?: return emptyList()
    val (nearTies, rest) = candidates.partition { it.score.score >= best - band }

    return nearTies.sortedWith(compareByDescending<SuggestionCandidate> { it.sightings }.thenByDescending { it.score.score }) +
        rest.sortedByDescending { it.score.score }
}
