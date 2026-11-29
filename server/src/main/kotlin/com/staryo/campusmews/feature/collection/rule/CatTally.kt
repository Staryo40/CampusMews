package com.staryo.campusmews.feature.collection.rule

import kotlin.uuid.Uuid

data class CatTally(
    val catId: Uuid,
    val count: Int,
)
