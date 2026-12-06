package com.staryo.campusmews.feature.capture.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class DeletePhotoViewModel(
    private val captures: CaptureRepository,
    private val account: AccountRepository,
    private val session: Session,
) : ViewModel() {
    private val _state = MutableStateFlow(DeletePhotoUiState())
    val state: StateFlow<DeletePhotoUiState> = _state.asStateFlow()
    private var checkJob: Job? = null

    init {
        viewModelScope.launch {
            session.state.collect { sessionState ->
                _state.update { it.copy(me = (sessionState as? SessionState.SignedIn)?.player?.id) }
            }
        }
    }

    // the confirm opens on this photo
    fun ask(captureId: Uuid) {
        if (_state.value.deleting) return
        checkJob?.cancel()
        _state.update { DeletePhotoUiState(me = it.me, captureId = captureId, checking = true) }
        checkJob =
            viewModelScope.launch {
                try {
                    coroutineScope {
                        val loadedHistory = async { account.history() }
                        val loadedCats = async { account.collection() }
                        val history = loadedHistory.await()
                        val names = loadedCats.await().associate { it.id to it.displayName }
                        val leaving = catsLeavingJournal(captureId, history)
                        val staying = history.firstOrNull { it.captureId == captureId }?.catIds.orEmpty() - leaving.toSet()
                        _state.update {
                            it.copy(
                                checking = false,
                                leaving = leaving.mapNotNull(names::get),
                                staying = staying.mapNotNull(names::get),
                            )
                        }
                    }
                } catch (_: ApiException) {
                    // the photo can still go, just without the note
                    _state.update { it.copy(checking = false) }
                }
            }
    }

    fun delete(onDeleted: () -> Unit = {}) {
        val captureId = _state.value.captureId ?: return
        if (_state.value.deleting || _state.value.checking) return
        _state.update { it.copy(deleting = true, failed = false) }
        viewModelScope.launch {
            try {
                captures.delete(captureId)
                _state.update { it.copy(deleting = false) }
                onDeleted()
            } catch (_: ApiException) {
                _state.update { it.copy(deleting = false, failed = true) }
            }
        }
    }
}
