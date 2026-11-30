package com.staryo.campusmews.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.feature.account.api.AccountApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

private const val SAMPLE_CREDENTIAL = "sample"

class SignInViewModel(
    private val session: Session,
    private val accountApi: AccountApi,
) : ViewModel() {
    private val _state = MutableStateFlow(SignInUiState())
    val state: StateFlow<SignInUiState> = _state.asStateFlow()
    private val _failed = Channel<SignInProvider>(Channel.CONFLATED)
    // the provider that couldn't sign you in
    val failed: Flow<SignInProvider> = _failed.receiveAsFlow()
    private var provider = SignInProvider.Google
    // what the last try sent, so trying again doesn't ask who to be again
    private var credential: String? = null

    fun signIn(provider: SignInProvider) {
        if (_state.value.busy != null) return
        this.provider = provider
        credential = null
        attempt {
            val options = accountApi.authOptions()
            // TODO: ask Google or GitHub for a credential
            if (!options.mock) _failed.trySend(provider)
            _state.update { it.copy(choosing = options.mock, samplePlayer = options.samplePlayer) }
        }
    }

    fun beSamplePlayer() {
        beginAs(SAMPLE_CREDENTIAL)
    }

    fun beNewPlayer() {
        beginAs(Uuid.random().toString())
    }

    fun cancelChoice() {
        _state.update { it.copy(choosing = false) }
    }

    fun tryAgain() {
        credential?.let { beginAs(it) } ?: signIn(provider)
    }

    private fun beginAs(credential: String) {
        if (_state.value.busy != null) return
        this.credential = credential
        _state.update { it.copy(choosing = false) }
        attempt { session.signIn(provider.id, credential) }
    }

    private fun attempt(action: suspend () -> Unit) {
        _state.update { it.copy(busy = provider) }
        viewModelScope.launch {
            try {
                action()
            } catch (_: ApiException) {
                _failed.trySend(provider)
            }
            _state.update { it.copy(busy = null) }
        }
    }
}
