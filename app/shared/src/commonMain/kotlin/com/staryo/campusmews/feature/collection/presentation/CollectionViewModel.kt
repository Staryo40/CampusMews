package com.staryo.campusmews.feature.collection.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.collection.data.CollectionRepository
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

class CollectionViewModel(
    private val repository: CollectionRepository,
    private val session: Session,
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
                    _state.update { it.copy(signedIn = viewerId != null, cats = emptyList(), history = emptyList()) }
                    load()
                }
        }
    }

    fun select(filter: GlobalFilter) {
        _state.update { it.copy(filter = filter) }
    }

    fun refresh() {
        load()
    }

    private fun load() {
        val signedIn = _state.value.signedIn
        loadJob?.cancel()
        _state.update { it.copy(loading = true, failure = null) }
        loadJob = viewModelScope.launch {
            try {
                coroutineScope {
                    val cats = async { repository.cats() }
                    val history = if (signedIn) async { repository.history() } else null
                    val loadedCats = cats.await()
                    val loadedHistory = history?.await().orEmpty()
                    _state.update { it.copy(cats = loadedCats, history = loadedHistory, loading = false) }
                }
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, failure = failureOf(e)) }
            }
        }
    }
}
