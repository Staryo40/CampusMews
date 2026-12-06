package com.staryo.campusmews.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.account.data.AccountRepository
import com.staryo.campusmews.feature.map.data.MapRepository
import com.staryo.campusmews.protocol.error.ErrorCode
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
    private val maps: MapRepository,
    private val session: Session,
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private var loadJob: Job? = null
    private var zonesJob: Job? = null

    init {
        viewModelScope.launch {
            session.state.collect { sessionState ->
                val signedIn = sessionState as? SessionState.SignedIn
                val player = signedIn?.player
                val providers = signedIn?.providers.orEmpty()
                val samePlayer = player?.id == _state.value.player?.id
                _state.update {
                    if (samePlayer) it.copy(player = player, providers = providers) else ProfileUiState(player, providers)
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

    // the sheet opens without them; a failure only leaves out the areas
    fun loadZones() {
        if (_state.value.zones.isNotEmpty() || zonesJob?.isActive == true) return
        zonesJob =
            viewModelScope.launch {
                try {
                    val zones = maps.mapData().zones
                    _state.update { it.copy(zones = zones) }
                } catch (_: ApiException) {
                }
            }
    }

    fun refresh() {
        load()
    }

    // null shows every photo
    fun showPhotosOf(cat: Uuid?) {
        _state.update { it.copy(photosOf = cat) }
    }

    // Edit and Delete open without what an earlier try left behind
    fun clearNotices() {
        _state.update { it.copy(problem = null, nameTaken = null, notSaved = false, pictureFailed = false, deleteFailed = false) }
    }

    fun rename(
        username: String,
        onSaved: () -> Unit = {},
    ) {
        val name = normalizeUsername(username)
        val problem = usernameFormatProblemOf(username)
        if (_state.value.saving) return
        _state.update { it.copy(problem = problem, nameTaken = null, notSaved = false) }
        if (problem != null) return
        if (name == _state.value.player?.username) return onSaved()
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                repository.rename(name)
                _state.update { it.copy(saving = false) }
                onSaved()
            } catch (e: ApiException) {
                val taken = e.code == ErrorCode.USERNAME_TAKEN
                _state.update { it.copy(saving = false, nameTaken = name.takeIf { taken }, notSaved = !taken) }
            }
        }
    }

    // null: the picked file couldn't be read as a picture
    fun setAvatar(photo: ByteArray?) {
        if (photo == null) _state.update { it.copy(pictureFailed = true) } else changePicture { repository.setAvatar(photo) }
    }

    fun clearAvatar() {
        changePicture { repository.clearAvatar() }
    }

    fun signOut(onLeft: () -> Unit = {}) {
        viewModelScope.launch {
            session.signOut()
            onLeft()
        }
    }

    fun deleteAccount(
        withPhotos: Boolean,
        onLeft: () -> Unit = {},
    ) {
        if (_state.value.deleting) return
        _state.update { it.copy(deleting = true, deleteFailed = false) }
        viewModelScope.launch {
            try {
                repository.deleteAccount(withPhotos)
                _state.update { it.copy(deleting = false) }
                onLeft()
            } catch (_: ApiException) {
                _state.update { it.copy(deleting = false, deleteFailed = true) }
            }
        }
    }

    private fun changePicture(change: suspend () -> Unit) {
        if (_state.value.savingPicture) return
        _state.update { it.copy(savingPicture = true, pictureFailed = false) }
        viewModelScope.launch {
            try {
                change()
                _state.update { it.copy(savingPicture = false) }
            } catch (_: ApiException) {
                _state.update { it.copy(savingPicture = false, pictureFailed = true) }
            }
        }
    }

    private fun load() {
        loadJob?.cancel()
        _state.update { it.copy(loading = true, loadFailure = null) }
        loadJob =
            viewModelScope.launch {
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
}
