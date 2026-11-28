package com.staryo.campusmews.feature.map.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.feature.map.data.MapRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class CatMapViewModel(
    private val catId: Uuid,
    private val repository: MapRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(CatMapUiState())
    val state: StateFlow<CatMapUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun toggleZones() {
        _state.update { it.copy(showZones = !it.showZones) }
    }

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
        loadJob = viewModelScope.launch {
            try {
                coroutineScope {
                    val map = if (knownMap == null) async { repository.mapData() } else null
                    val detail = async { repository.detail(catId) }
                    val loadedMap = map?.await() ?: knownMap
                    val loadedDetail = detail.await()
                    _state.update { it.copy(map = loadedMap, detail = loadedDetail, loading = false) }
                }
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, failure = failureOf(e)) }
            }
        }
    }
}
