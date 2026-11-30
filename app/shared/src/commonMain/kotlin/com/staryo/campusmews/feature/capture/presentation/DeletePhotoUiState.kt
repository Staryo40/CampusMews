package com.staryo.campusmews.feature.capture.presentation

import kotlin.uuid.Uuid

data class DeletePhotoUiState(
    // whose photos can be deleted; null for guests
    val me: Uuid? = null,
    val captureId: Uuid? = null,
    // working out what the photo takes with it
    val checking: Boolean = false,
    // the names of the cats in the photo: it's your only photo of these, so they leave your journal
    val leaving: List<String> = emptyList(),
    val staying: List<String> = emptyList(),
    val deleting: Boolean = false,
    val failed: Boolean = false,
)
