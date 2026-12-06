package com.staryo.campusmews.feature.capture.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class CaptureSummaryViewModel(
    private val captureId: Uuid,
    private val repository: CaptureRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(CaptureSummaryUiState())
    val state: StateFlow<CaptureSummaryUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun selectMain(catId: Uuid) {
        _state.update { it.copy(mainCatId = catId, wholePhoto = false) }
    }

    fun selectWholePhoto() {
        _state.update { it.copy(wholePhoto = true) }
    }

    fun refresh() {
        load()
    }

    private fun load() {
        loadJob?.cancel()
        _state.update { it.copy(loading = true, failure = null) }
        loadJob =
            viewModelScope.launch {
                try {
                    val summary = repository.summary(captureId)
                    _state.update { it.copy(summary = summary, loading = false) }
                } catch (e: ApiException) {
                    _state.update { it.copy(loading = false, failure = failureOf(e)) }
                }
            }
    }
}
