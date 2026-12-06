package com.staryo.campusmews.feature.capture.rule.match

import com.staryo.campusmews.feature.capture.rule.match.score.MatchAggregation
import kotlin.uuid.Uuid

internal object MatchFixtures {
    val catA = Uuid.parse("00000000-0000-0000-0000-00000000000a")
    val catB = Uuid.parse("00000000-0000-0000-0000-00000000000b")

    fun settings(aggregation: MatchAggregation = MatchAggregation.MAX) =
        MatchSettings(
            aggregation = aggregation,
            softMaxT = 0.05,
            locationFloorM = 30.0,
            locationWeightPer100m = 0.1,
            thresholds = mapOf(MatchAggregation.MAX to 0.8, MatchAggregation.MEAN to 0.79, MatchAggregation.SOFT_MAX to 0.75),
            askThresholds = mapOf(MatchAggregation.MAX to 0.66, MatchAggregation.MEAN to 0.66, MatchAggregation.SOFT_MAX to 0.61),
            topK = 5,
        )
}
