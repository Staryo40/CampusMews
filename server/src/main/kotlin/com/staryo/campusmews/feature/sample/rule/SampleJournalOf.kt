package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.json.Json

fun sampleJournalOf(json: String): SampleJournal = Json.decodeFromString<SampleJournal>(json)
