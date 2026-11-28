package com.staryo.campusmews.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.common.session.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MOCK_PROVIDER = "google"
private const val MOCK_CREDENTIAL = "mock"

class SignInViewModel(private val session: Session) : ViewModel() {
    private val _state = MutableStateFlow(SignInUiState())
    val state: StateFlow<SignInUiState> = _state.asStateFlow()

    fun signIn() {
        if (_state.value.busy) return
        
        _state.update { it.copy(busy = true, failure = null) }
        
        viewModelScope.launch {
            try {
                session.signIn(MOCK_PROVIDER, MOCK_CREDENTIAL)
                _state.update { it.copy(busy = false) }
            } catch (e: ApiException) {
                _state.update { it.copy(busy = false, failure = failureOf(e)) }
            }
        }
    }
}
