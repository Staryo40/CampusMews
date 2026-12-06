package com.staryo.campusmews.feature.collection.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.collection.data.CollectionRepository
import com.staryo.campusmews.rule.geo.captureZone
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CollectionViewModel(
    private val repository: CollectionRepository,
    private val session: Session,
    private val locationSource: LocationSource,
) : ViewModel() {
    private val _state = MutableStateFlow(CollectionUiState())
    val state: StateFlow<CollectionUiState> = _state.asStateFlow()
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
                (fix as? LocationFix.At)?.let { captureZone(it.location, zones)?.name }
            }.collect { zone -> _state.update { it.copy(yourZone = zone) } }
        }
        loadZones()
    }

    fun selectMode(mode: CollectionMode) {
        _state.update { it.copy(mode = mode) }
    }

    fun toggleOnlyNotMet() {
        _state.update { it.copy(onlyNotMet = !it.onlyNotMet) }
    }

    fun applyZones(ticked: Set<String>) {
        _state.update { it.copy(ticked = ticked) }
    }

    fun removeZone(name: String) {
        _state.update { it.copy(ticked = it.ticked - name) }
    }

    fun selectView(view: CollectionView) {
        _state.update { it.copy(view = view) }
    }

    fun refresh() {
        load()
        if (_state.value.zones.isEmpty()) loadZones()
    }

    // a kept tab shows what it had at once, then catches up; the first load is the view model's own
    fun onShown() {
        if (loadJob != null && !_state.value.loading) refresh()
    }

    private fun load() {
        loadJob?.cancel()
        _state.update { it.copy(loading = true, failure = null) }
        loadJob =
            viewModelScope.launch {
                try {
                    val cats = repository.cats()
                    _state.update { it.copy(cats = cats, loading = false) }
                } catch (e: ApiException) {
                    _state.update { it.copy(loading = false, failure = failureOf(e)) }
                }
            }
    }

    // the zones only feed the Zones sheet, so a failure leaves it empty rather than blocking the cats
    private fun loadZones() {
        viewModelScope.launch {
            try {
                val zones = repository.zones()
                _state.update { it.copy(zones = zones) }
            } catch (_: ApiException) {
            }
        }
    }
}
