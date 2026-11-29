package com.staryo.campusmews.feature.sample.rule

import kotlinx.serialization.Serializable

@Serializable
data class SampleJournal(
    val players: List<SamplePlayer>,
    val cats: List<SampleCat>,
    val photos: List<SamplePhoto>,
)
