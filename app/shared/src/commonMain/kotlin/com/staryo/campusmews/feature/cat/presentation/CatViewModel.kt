package com.staryo.campusmews.feature.cat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.feature.cat.data.CatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class CatViewModel(
    private val id: Uuid,
    private val repository: CatRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(CatUiState())
    val state: StateFlow<CatUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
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
                    val detail = repository.detail(id)
                    _state.update { it.copy(detail = detail, loading = false) }
                } catch (e: ApiException) {
                    _state.update { it.copy(loading = false, failure = failureOf(e)) }
                }
            }
    }
}
