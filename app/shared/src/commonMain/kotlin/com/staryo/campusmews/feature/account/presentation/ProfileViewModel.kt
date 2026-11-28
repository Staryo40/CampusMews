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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: AccountRepository,
    private val session: Session,
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            session.state.collect { sessionState ->
                val player = (sessionState as? SessionState.SignedIn)?.player
                val samePlayer = player?.id == _state.value.player?.id
                _state.update { it.copy(player = player, stats = if (samePlayer) it.stats else null) }
                if (player != null && !samePlayer) loadStats()
            }
        }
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

    private fun loadStats() {
        launchAction { _state.update { it.copy(stats = repository.stats()) } }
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
