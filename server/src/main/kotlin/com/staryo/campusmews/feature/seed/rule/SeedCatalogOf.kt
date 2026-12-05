package com.staryo.campusmews.feature.seed.rule

import kotlinx.serialization.json.Json

fun seedCatalogOf(json: String): SeedCatalog = Json.decodeFromString<SeedCatalog>(json)
