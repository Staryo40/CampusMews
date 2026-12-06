package com.staryo.campusmews.common.session

import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.Connectivity
import com.staryo.campusmews.feature.account.api.AccountApi
import com.staryo.campusmews.model.player.Player
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.protocol.request.CredentialKind
import com.staryo.campusmews.protocol.response.SignInResponse
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class Session(
    private val accountApi: AccountApi,
    private val tokens: TokenStore,
    private val connectivity: Connectivity,
    scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val signups: SignupStore? = null,
) {
    private val _state = MutableStateFlow<SessionState>(SessionState.Restoring)
    val state: StateFlow<SessionState> = _state.asStateFlow()
    private val _ended = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    // the server refused the token; signing out yourself never fires it
    val ended: SharedFlow<Unit> = _ended.asSharedFlow()

    init {
        tokens.token
            .filter { it == null }
            .onEach {
                if (_state.value is SessionState.SignedIn) {
                    _state.value = SessionState.Guest
                    _ended.tryEmit(Unit)
                }
            }.launchIn(scope)
    }

    suspend fun restore() {
        if (tokens.current() == null) {
            _state.value =
                signups?.read()?.let { SessionState.NeedsUsername(it.signupToken, it.playerId, it.username) } ?: SessionState.Guest
            return
        }

        _state.value = SessionState.Restoring
        _state.value =
            try {
                accountApi.me().let { SessionState.SignedIn(it.player, it.providers) }
            } catch (e: ApiException) {
                when {
                    e.code == ErrorCode.APP_TOO_OLD -> SessionState.TooOld
                    e.status == HttpStatusCode.Unauthorized.value -> SessionState.Guest
                    e.status == null && !connectivity.isOnline() -> SessionState.Offline
                    else -> SessionState.Unreachable
                }
            }
    }

    suspend fun signIn(
        provider: String,
        credential: String,
        kind: CredentialKind = CredentialKind.ID_TOKEN,
        redirectUri: String? = null,
        codeVerifier: String? = null,
    ) {
        accept(accountApi.signIn(provider, credential, kind, redirectUri, codeVerifier))
    }

    suspend fun completeSignup(username: String) {
        val current = _state.value
        check(current is SessionState.NeedsUsername) { "No sign-up in progress" }
        val response =
            try {
                accountApi.completeSignup(current.signupToken, username)
            } catch (e: ApiException) {
                if (e.status == HttpStatusCode.Unauthorized.value) {
                    // it waited too long to be finished
                    cancelSignup()
                    _ended.tryEmit(Unit)
                }
                throw e
            }
        accept(response)
    }

    // so closing the app doesn't lose it
    fun keepSignupName(username: String) {
        val current = _state.value as? SessionState.NeedsUsername ?: return
        signups?.save(SignupDraft(current.signupToken, current.playerId, username))
    }

    fun cancelSignup() {
        signups?.clear()
        _state.update { if (it is SessionState.NeedsUsername) SessionState.Guest else it }
    }

    fun updatePlayer(player: Player) {
        _state.update { if (it is SessionState.SignedIn) it.copy(player = player) else it }
    }

    // Guest first, so clearing the token doesn't read as the server ending the session
    suspend fun signOut() {
        _state.value = SessionState.Guest
        tokens.clear()
    }

    suspend fun retry() {
        restore()
    }

    private fun accept(response: SignInResponse) {
        _state.value =
            when (response) {
                is SignInResponse.SignedIn -> {
                    signups?.clear()
                    tokens.save(response.accessToken)
                    SessionState.SignedIn(response.me.player, response.me.providers)
                }

                is SignInResponse.NeedsUsername -> {
                    signups?.save(SignupDraft(response.signupToken, response.playerId))
                    SessionState.NeedsUsername(response.signupToken, response.playerId)
                }
            }
    }
}
