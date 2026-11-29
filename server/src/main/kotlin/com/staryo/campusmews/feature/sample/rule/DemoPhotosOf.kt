package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.json.Json

fun demoPhotosOf(json: String): List<DemoPhoto> = Json.decodeFromString<List<DemoPhoto>>(json)
