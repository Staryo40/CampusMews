package com.staryo.campusmews.feature.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.feature.map.data.MapRepository
import com.staryo.campusmews.rule.map.zoneColours
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.uuid.Uuid

class CatMapViewModel(
    private val catId: Uuid,
    photoId: Uuid?,
    private val repository: MapRepository,
    private val locationSource: LocationSource,
    private val workDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {
    private val _state = MutableStateFlow(CatMapUiState(selectedPhoto = photoId))
    val state: StateFlow<CatMapUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            locationSource.location.collect { fix -> _state.update { it.copy(player = (fix as? LocationFix.At)?.location) } }
        }
        load()
    }

    fun toggleBorders() {
        _state.update { it.copy(showBorders = !it.showBorders) }
    }

    // null closes the card
    fun selectPhoto(captureId: Uuid?) {
        _state.update { it.copy(selectedPhoto = captureId) }
    }

    fun refresh() {
        load()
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
                        val detail = async { repository.detail(catId) }
                        val loadedMap = map?.await()
                        if (loadedMap != null) {
                            val tints = withContext(workDispatcher) { zoneColours(loadedMap.zones, ZONE_TINTS) }
                            _state.update { it.copy(map = loadedMap, zoneTints = tints) }
                        }
                        val loadedDetail = detail.await()
                        _state.update { it.copy(detail = loadedDetail, loading = false) }
                    }
                } catch (e: ApiException) {
                    _state.update { it.copy(loading = false, failure = failureOf(e)) }
                }
            }
    }
}
