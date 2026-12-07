package com.staryo.campusmews.feature.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.map.data.MapRepository
import com.staryo.campusmews.rule.geo.captureZone
import com.staryo.campusmews.rule.map.zoneColours
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MapViewModel(
    private val repository: MapRepository,
    private val session: Session,
    private val locationSource: LocationSource,
    private val workDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val _state = MutableStateFlow(MapUiState())
    val state: StateFlow<MapUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            session.state
                .filter { it is SessionState.Guest || it is SessionState.SignedIn }
                .map { (it as? SessionState.SignedIn)?.player?.id }
                .distinctUntilChanged()
                .collect { viewerId ->
                    _state.update { it.copy(signedIn = viewerId != null, cats = emptyList(), onlyNotMet = false) }
                    load()
                }
        }
        viewModelScope.launch {
            combine(locationSource.location, _state.map { it.zones }.distinctUntilChanged()) { fix, zones ->
                val at = (fix as? LocationFix.At)?.location
                at to at?.let { captureZone(it, zones)?.name }
            }.collect { (player, zone) -> _state.update { it.copy(player = player, yourZone = zone) } }
        }
    }

    fun selectMode(mode: MapMode) {
        _state.update { it.copy(mode = mode) }
    }

    fun toggleOnlyNotMet() {
        _state.update { it.copy(onlyNotMet = !it.onlyNotMet) }
    }

    fun applyZones(ticked: Set<String>) {
        _state.update { it.copy(ticked = ticked) }
    }

    // the chip's ✕: the hunt filter and the zones together
    fun clearFilters() {
        _state.update { it.copy(onlyNotMet = false, ticked = emptySet()) }
    }

    fun toggleBorders() {
        _state.update { it.copy(showBorders = !it.showBorders) }
    }

    // another screen's zone: all its cats, its borders and its card
    fun focusOn(zone: String) {
        _state.update { it.copy(mode = MapMode.All, onlyNotMet = false, ticked = setOf(zone), showBorders = true, focus = zone) }
    }

    fun onFocusShown() {
        _state.update { it.copy(focus = null) }
    }

    fun refresh() {
        load()
    }

    // a kept tab shows what it had at once, then catches up; the first load is the view model's own
    fun onShown() {
        if (loadJob != null && !_state.value.loading) refresh()
    }

    private fun load() {
        val knownMap = _state.value.map

        loadJob?.cancel()
        _state.update { it.copy(loading = true, failure = null) }
        loadJob =
            viewModelScope.launch {
                try {
                    coroutineScope {
                        val map = if (knownMap == null) async { repository.mapData() } else null
                        val cats = async { repository.cats() }
                        val loadedMap = map?.await()
                        if (loadedMap != null) {
                            val tints = withContext(workDispatcher) { zoneColours(loadedMap.zones, ZONE_TINTS) }
                            _state.update { it.copy(map = loadedMap, zoneTints = tints) }
                        }
                        val loadedCats = cats.await()
                        _state.update { it.copy(cats = loadedCats, loading = false) }
                    }
                } catch (e: ApiException) {
                    _state.update { it.copy(loading = false, failure = failureOf(e)) }
                }
            }
    }
}
