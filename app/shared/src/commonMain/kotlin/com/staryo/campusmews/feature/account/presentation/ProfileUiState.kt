package com.staryo.campusmews.feature.account.presentation

import com.staryo.campusmews.common.network.Failure
import com.staryo.campusmews.model.capture.CaptureHistoryEntry
import com.staryo.campusmews.model.cat.CatSummary
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.model.player.PlayerStats
import com.staryo.campusmews.rule.username.UsernameFormatProblem
import kotlin.uuid.Uuid

data class ProfileUiState(
    val player: Player? = null,
    val providers: List<String> = emptyList(),
    // null until the first load
    val stats: PlayerStats? = null,
    val history: List<CaptureHistoryEntry>? = null,
    // the map's zones, for the areas of the ones you've walked
    val zones: List<Zone> = emptyList(),
    // your collection, for the cats' names and covers
    val cats: List<CatSummary> = emptyList(),
    // only photos of this cat
    val photosOf: Uuid? = null,
    val loading: Boolean = false,
    val loadFailure: Failure? = null,
    // Edit: what's wrong with the typed name, then how saving it or the picture goes
    val problem: UsernameFormatProblem? = null,
    val nameTaken: String? = null,
    val saving: Boolean = false,
    val notSaved: Boolean = false,
    val savingPicture: Boolean = false,
    val pictureFailed: Boolean = false,
    val deleting: Boolean = false,
    val deleteFailed: Boolean = false,
) {
    val photoCats: List<PhotoCat> get() = photoCatsOf(history.orEmpty(), cats)

    // the filter's cat, as long as you still have photos of it
    val filterCat: CatSummary? get() = photoCats.firstOrNull { it.cat.id == photosOf }?.cat

    val shown: List<CaptureHistoryEntry> get() = filterCat.let { cat -> history.orEmpty().filter { cat == null || cat.id in it.catIds } }
}
