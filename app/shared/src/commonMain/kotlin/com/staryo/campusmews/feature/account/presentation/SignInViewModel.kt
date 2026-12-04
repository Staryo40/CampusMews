package com.staryo.campusmews.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.feature.account.data.ProviderLauncher
import com.staryo.campusmews.feature.account.data.ProviderRedirects
import com.staryo.campusmews.feature.account.data.ProviderRequest
import com.staryo.campusmews.feature.account.data.ProviderResult
import com.staryo.campusmews.protocol.response.AuthOptions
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
    private val redirects: ProviderRedirects? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(SignInUiState())
    val state: StateFlow<SignInUiState> = _state.asStateFlow()
    private val _failed = Channel<SignInProvider>(Channel.CONFLATED)
    // the provider that couldn't sign you in
    val failed: Flow<SignInProvider> = _failed.receiveAsFlow()
    private var provider = SignInProvider.Google
    // what the last try sent, so trying again doesn't ask who to be again
    private var credential: String? = null
    // the screen's way to ask Google or GitHub; only while it's shown
    private var launcher: ProviderLauncher? = null

    fun signIn(provider: SignInProvider) {
        if (_state.value.busy != null) return
        this.provider = provider
        credential = null
        attempt {
            val options = accountApi.authOptions()
            if (options.mock) {
                _state.update { it.copy(choosing = true, samplePlayer = options.samplePlayer) }
            } else {
                askProvider(options)
            }
        }
    }

    fun attach(launcher: ProviderLauncher) {
        this.launcher = launcher
    }

    fun detach(launcher: ProviderLauncher) {
        if (this.launcher === launcher) this.launcher = null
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

    private suspend fun askProvider(options: AuthOptions) {
        val launcher = launcher
        val clientId = if (provider == SignInProvider.Google) options.googleClientId else options.githubClientId
        val publicUrl = options.publicUrl
        if (launcher == null || redirects == null || clientId == null || publicUrl == null) {
            _failed.trySend(provider)
            return
        }
        val state = redirects.expect(provider, launcher.target)
        val request = ProviderRequest(provider, clientId, "$publicUrl/auth/${provider.id}/callback", state)
        when (val result = launcher.begin(request)) {
            is ProviderResult.Credential -> session.signIn(provider.id, result.value, result.kind)
            ProviderResult.Failed -> _failed.trySend(provider)
            ProviderResult.Redirecting, ProviderResult.Cancelled -> Unit
        }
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
