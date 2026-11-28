package com.staryo.campusmews.feature.capture.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.model.capture.CaptureSummary
import com.staryo.campusmews.model.capture.CatReveal
import kotlin.uuid.Uuid

data class CaptureSummaryUiState(
    val summary: CaptureSummary? = null,
    val mainCatId: Uuid? = null,
    val loading: Boolean = false,
    val failure: Failure? = null,
) {
    private val reveals: List<CatReveal> get() = summary?.let { listOf(it.main) + it.others }.orEmpty()

    val main: CatReveal? get() = reveals.firstOrNull { it.cat.id == mainCatId } ?: summary?.main

    val others: List<CatReveal> get() = reveals.filter { it != main }
}
