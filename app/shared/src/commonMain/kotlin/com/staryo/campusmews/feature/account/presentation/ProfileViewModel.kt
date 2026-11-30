package com.staryo.campusmews.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.rule.username.normalizeUsername
import com.staryo.campusmews.rule.username.usernameFormatProblemOf
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class ProfileViewModel(
    private val repository: AccountRepository,
    private val session: Session,
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            session.state.collect { sessionState ->
                val player = (sessionState as? SessionState.SignedIn)?.player
                val samePlayer = player?.id == _state.value.player?.id
                _state.update {
                    if (samePlayer) it.copy(player = player) else it.copy(player = player, stats = null, history = null, cats = emptyList(), photosOf = null)
                }
                if (samePlayer) return@collect
                loadJob?.cancel()
                if (player != null) load()
            }
        }
    }

    // a kept tab shows what it had at once, then catches up; the first load is the view model's own
    fun onShown() {
        if (_state.value.player != null && loadJob != null && !_state.value.loading) load()
    }

    fun refresh() {
        load()
    }

    // null shows every photo
    fun showPhotosOf(cat: Uuid?) {
        _state.update { it.copy(photosOf = cat) }
    }

    fun rename(username: String) {
        val problem = usernameFormatProblemOf(username)
        _state.update { it.copy(problem = problem) }
        if (problem != null) return
        launchAction { repository.rename(normalizeUsername(username)) }
    }

    fun setAvatar(photo: ByteArray) {
        launchAction { repository.setAvatar(photo) }
    }

    fun clearAvatar() {
        launchAction { repository.clearAvatar() }
    }

    fun signOut() {
        viewModelScope.launch { session.signOut() }
    }

    fun askDelete() {
        _state.update { it.copy(confirmingDelete = true) }
    }

    fun cancelDelete() {
        _state.update { it.copy(confirmingDelete = false) }
    }

    fun confirmDelete() {
        _state.update { it.copy(confirmingDelete = false) }
        launchAction { repository.deleteAccount() }
    }

    private fun load() {
        loadJob?.cancel()
        _state.update { it.copy(loading = true, loadFailure = null) }
        loadJob = viewModelScope.launch {
            try {
                coroutineScope {
                    val stats = async { repository.stats() }
                    val history = async { repository.history() }
                    val cats = async { repository.collection() }
                    val loadedStats = stats.await()
                    val loadedHistory = history.await()
                    val loadedCats = cats.await()
                    _state.update { it.copy(stats = loadedStats, history = loadedHistory, cats = loadedCats, loading = false) }
                }
            } catch (e: ApiException) {
                _state.update { it.copy(loading = false, loadFailure = failureOf(e)) }
            }
        }
    }

    private fun launchAction(action: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, failure = null) }
        viewModelScope.launch {
            try {
                action()
                _state.update { it.copy(busy = false) }
            } catch (e: ApiException) {
                _state.update { it.copy(busy = false, failure = failureOf(e)) }
            }
        }
    }
}
