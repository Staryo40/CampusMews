package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.model.player.PlayerStats
import com.staryo.campusmews.rule.username.UsernameFormatProblem
import kotlin.uuid.Uuid

data class ProfileUiState(
    val player: Player? = null,
    // null until the first load
    val stats: PlayerStats? = null,
    val history: List<CaptureHistoryEntry>? = null,
    // your collection, for the cats' names and covers
    val cats: List<CatSummary> = emptyList(),
    // only photos of this cat
    val photosOf: Uuid? = null,
    val loading: Boolean = false,
    val loadFailure: Failure? = null,
    val problem: UsernameFormatProblem? = null,
    val busy: Boolean = false,
    val failure: Failure? = null,
    val confirmingDelete: Boolean = false,
) {
    val photoCats: List<PhotoCat> get() = photoCatsOf(history.orEmpty(), cats)

    // the filter's cat, as long as you still have photos of it
    val filterCat: CatSummary? get() = photoCats.firstOrNull { it.cat.id == photosOf }?.cat

    val shown: List<CaptureHistoryEntry> get() = filterCat.let { cat -> history.orEmpty().filter { cat == null || cat.id in it.catIds } }
}
