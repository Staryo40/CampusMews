package com.staryo.campusmews.feature.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.map.data.MapRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class MapViewModel(
    private val repository: MapRepository,
    private val session: Session,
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
                    _state.update { it.copy(signedIn = viewerId != null, cats = emptyList(), selectedCat = null) }
                    load()
                }
        }
    }

    fun select(filter: CatFilter) {
        _state.update { it.copy(filter = filter) }
    }

    fun toggleZone(name: String) {
        _state.update { it.copy(zoneFilter = if (name in it.zoneFilter) it.zoneFilter - name else it.zoneFilter + name) }
    }

    fun toggleZones() {
        _state.update { it.copy(showZones = !it.showZones) }
    }

    fun selectCat(id: Uuid?) {
        _state.update { it.copy(selectedCat = id) }
    }

    fun refresh() {
        load()
    }

    private fun load() {
        val knownMap = _state.value.map
        
        loadJob?.cancel()
        _state.update { it.copy(loading = true, failure = null) }
        loadJob = viewModelScope.launch {
            try {
                coroutineScope {
                    val map = if (knownMap == null) async { repository.mapData() } else null
                    val cats = async { repository.cats() }
                    val loadedMap = map?.await() ?: knownMap
                    val loadedCats = cats.await()
                    _state.update { it.copy(map = loadedMap, cats = loadedCats, loading = false) }
                }
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, failure = failureOf(e)) }
            }
        }
    }
}
