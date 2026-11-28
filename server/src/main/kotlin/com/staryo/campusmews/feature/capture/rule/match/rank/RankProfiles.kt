package com.staryo.campusmews.feature.capture.rule.match.rank

import com.staryo.campusmews.feature.capture.rule.match.MatchSettings
import com.staryo.campusmews.feature.capture.rule.match.score.ScoreFormula
import com.staryo.campusmews.feature.capture.rule.match.score.appearance
import com.staryo.campusmews.feature.common.rule.haversineM
import com.staryo.campusmews.model.common.GeoLocation

fun rankProfiles(
    query: FloatArray,
    location: GeoLocation,
    gallery: List<GalleryEntry>,
    settings: MatchSettings,
    formula: ScoreFormula,
): List<ProfileScore> {
    return gallery
        .groupBy { it.profileId }
        .map { (profileId, entries) ->
            val similarity = appearance(query, entries.map { it.vector }, settings.aggregation, settings.softMaxT)
            val distance = entries.minOf { haversineM(location, it.sighting) }
            
            ProfileScore(profileId, formula.score(similarity, distance), similarity, distance)
        }
        .sortedByDescending { it.score }
}
