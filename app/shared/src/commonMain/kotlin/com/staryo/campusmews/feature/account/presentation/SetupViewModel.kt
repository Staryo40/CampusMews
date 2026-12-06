package com.staryo.campusmews.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.account.data.LocationAskStore
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.rule.username.USERNAME_MAX_LENGTH
import com.staryo.campusmews.rule.username.UsernameFormatProblem
import com.staryo.campusmews.rule.username.normalizeUsername
import com.staryo.campusmews.rule.username.usernameFormatProblemOf
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SetupNotice { PictureNotKept, NotSaved }

class SetupViewModel(
    private val session: Session,
    private val account: AccountRepository,
    // null where the app can't take photos: no location page there
    private val locationAsk: LocationAskStore? = null,
) : ViewModel() {
    private val _state = MutableStateFlow(SetupUiState())
    val state: StateFlow<SetupUiState> = _state.asStateFlow()

    // the second page, after the journal has started
    private val _askingLocation = MutableStateFlow(false)
    val askingLocation: StateFlow<Boolean> = _askingLocation.asStateFlow()
    private val _notices = Channel<SetupNotice>(Channel.BUFFERED)
    val notices: Flow<SetupNotice> = _notices.receiveAsFlow()

    init {
        viewModelScope.launch {
            session.state.collect { sessionState ->
                val signup = sessionState as? SessionState.NeedsUsername
                if (signup?.signupToken != _state.value.signupToken) {
                    _state.value =
                        SetupUiState(
                            signup?.signupToken,
                            signup?.playerId,
                            signup?.username.orEmpty(),
                            problem = typedProblemOf(signup?.username.orEmpty()),
                        )
                }
            }
        }
    }

    fun change(username: String) {
        val name = username.take(USERNAME_MAX_LENGTH)
        if (_state.value.checking) return
        _state.update { it.copy(username = name, problem = typedProblemOf(name), nameTaken = null) }
        session.keepSignupName(name)
    }

    // null: the picked file couldn't be read as a picture
    fun setPicture(picture: ByteArray?) {
        _state.update { it.copy(picture = picture) }
        if (picture == null) _notices.trySend(SetupNotice.PictureNotKept)
    }

    fun submit() {
        val current = _state.value
        if (current.checking || !current.canContinue) return
        val problem = usernameFormatProblemOf(current.username)
        if (problem != null) {
            _state.update { it.copy(problem = problem) }
            return
        }
        val name = normalizeUsername(current.username)
        _state.update { it.copy(checking = true) }
        // raised before signing in, so the first page doesn't close onto the app for a moment
        _askingLocation.value = locationAsk?.asked() == false
        viewModelScope.launch {
            try {
                session.completeSignup(name)
                if (_askingLocation.value) locationAsk?.markAsked()
            } catch (e: ApiException) {
                _askingLocation.value = false
                _state.update { it.copy(checking = false) }
                when {
                    e.code == ErrorCode.USERNAME_TAKEN -> _state.update { it.copy(nameTaken = name) }

                    // the session has already said so
                    e.status == HttpStatusCode.Unauthorized.value -> Unit

                    else -> _notices.trySend(SetupNotice.NotSaved)
                }
                return@launch
            }
            current.picture?.let { send(it) }
        }
    }

    fun leaveLocation() {
        _askingLocation.value = false
    }

    fun cancel() {
        if (!_state.value.checking) session.cancelSignup()
    }

    private suspend fun send(picture: ByteArray) {
        try {
            account.setAvatar(picture)
        } catch (_: ApiException) {
            _notices.trySend(SetupNotice.PictureNotKept)
        }
    }

    // while typing, only what can't become right by typing more
    private fun typedProblemOf(username: String): UsernameFormatProblem? =
        usernameFormatProblemOf(username).takeIf { it == UsernameFormatProblem.INVALID_CHARACTER && username.isNotBlank() }
}
