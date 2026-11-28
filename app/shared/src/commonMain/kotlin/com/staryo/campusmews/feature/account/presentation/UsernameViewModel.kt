package com.staryo.campusmews.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.rule.username.normalizeUsername
import com.staryo.campusmews.rule.username.usernameFormatProblemOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UsernameViewModel(private val session: Session) : ViewModel() {
    private val _state = MutableStateFlow(UsernameUiState())
    val state: StateFlow<UsernameUiState> = _state.asStateFlow()

    fun change(username: String) {
        _state.update { it.copy(username = username, problem = null, failure = null) }
    }

    fun submit() {
        val current = _state.value
        if (current.busy) return
        
        val problem = usernameFormatProblemOf(current.username)
        if (problem != null) {
            _state.update { it.copy(problem = problem) }
            return
        }
        
        _state.update { it.copy(busy = true, failure = null) }
        viewModelScope.launch {
            try {
                session.completeSignup(normalizeUsername(current.username))
                _state.update { it.copy(busy = false) }
            } catch (e: ApiException) {
                _state.update { it.copy(busy = false, failure = failureOf(e)) }
            }
        }
    }
}
