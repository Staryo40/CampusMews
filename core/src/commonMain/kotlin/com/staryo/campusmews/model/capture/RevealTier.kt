package com.staryo.campusmews.model.capture

import kotlinx.serialization.Serializable

@Serializable
enum class RevealTier {
    MATCHED,
    SUSPECTED,
    NEW,
}
