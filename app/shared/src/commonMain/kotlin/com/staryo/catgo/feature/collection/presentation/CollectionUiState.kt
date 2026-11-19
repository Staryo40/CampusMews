package com.staryo.catgo.feature.collection.presentation

import com.staryo.catgo.common.network.Failure
import com.staryo.catgo.model.capture.CaptureHistoryEntry
import com.staryo.catgo.model.cat.CatSummary

data class CollectionUiState(
    val signedIn: Boolean = false,
    val cats: List<CatSummary> = emptyList(),
    val history: List<CaptureHistoryEntry> = emptyList(),
    val filter: GlobalFilter = GlobalFilter.All,
    val loading: Boolean = false,
    val failure: Failure? = null,
) {
    val personal: List<CatSummary> get() = cats.filter { it.caughtByMe == true }
    val global: List<CatSummary>
        get() = if (signedIn && filter == GlobalFilter.NotCaught) cats.filter { it.caughtByMe == false } else cats
}
