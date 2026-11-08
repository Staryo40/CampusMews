package com.staryo.catgo.feature.capture.rule.match.rank

import com.staryo.catgo.feature.capture.rule.match.MatchSettings
import com.staryo.catgo.feature.capture.rule.match.score.ScoreFormula
import com.staryo.catgo.feature.capture.rule.match.score.appearance
import com.staryo.catgo.feature.capture.rule.match.score.haversineM
import com.staryo.catgo.model.common.GeoLocation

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
