package com.staryo.campusmews.feature.capture.rule.match

import com.staryo.campusmews.feature.capture.rule.match.score.MatchAggregation
import java.nio.file.Files
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertEquals

class MatchSettingsTest {
    @Test
    fun readsTrackASettingsFile() {
        val file = Files.createTempFile("settings", ".json")
        file.writeText(
            """
            {
            "match":{
                "aggregation":"max",
                "soft_max_t":0.05,
                "location_floor_m":30,
                "location_weight_per_100m":0.1,
                "top_k":5
                },
             "decide":{
                "thresholds":{
                    "max":0.7997,
                    "mean":0.794,
                    "soft_max":0.7548
                    },
                "ask_thresholds":{
                    "max":0.66,
                    "mean":0.66,
                    "soft_max":0.61
                    }
                }
            }
            """
        )
        
        val settings = MatchSettings.read(file)
        assertEquals(MatchAggregation.MAX, settings.aggregation)
        assertEquals(0.05, settings.softMaxT)
        assertEquals(30.0, settings.locationFloorM)
        assertEquals(0.1, settings.locationWeightPer100m)
        assertEquals(0.7997, settings.thresholds.getValue(MatchAggregation.MAX))
        assertEquals(0.7548, settings.thresholds.getValue(MatchAggregation.SOFT_MAX))
        assertEquals(0.61, settings.askThresholds.getValue(MatchAggregation.SOFT_MAX))
        assertEquals(5, settings.topK)
    }
}
