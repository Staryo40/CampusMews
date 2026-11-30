package com.staryo.campusmews.feature.capture.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.failureOf
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.rule.geo.captureLocationName
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class CaptureViewModel(
    private val repository: CaptureRepository,
    private val locationSource: LocationSource,
) : ViewModel() {
    private val _state = MutableStateFlow(CaptureUiState())
    val state: StateFlow<CaptureUiState> = _state.asStateFlow()
    private val boundary = MutableStateFlow<CampusBoundary?>(null)
    private var zones: List<Zone> = emptyList()
    private val _revealed = Channel<Uuid>(Channel.BUFFERED)
    val revealed: Flow<Uuid> = _revealed.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(locationSource.location, boundary) { location, boundary ->
                boundary?.let { shutterBlockOf(location, it) }
            }.collect { block -> _state.update { it.copy(block = block) } }
        }
        loadBoundary()
    }

    fun shoot(photo: ByteArray) {
        val location = (locationSource.location.value as? LocationFix.At)?.location
        
        if (!_state.value.canShoot || location == null) return
        
        send(PendingUpload(photo, location, Uuid.random()))
    }

    fun tryAgain() {
        val failed = _state.value.phase as? CapturePhase.Failed ?: return
        send(failed.upload)
    }

    fun finishReveal() {
        val phase = _state.value.phase as? CapturePhase.Revealing ?: return
        _state.update { it.copy(phase = CapturePhase.Ready) }
        _revealed.trySend(phase.summary.captureId)
    }

    fun backToCamera() {
        _state.update { it.copy(phase = CapturePhase.Ready) }
    }

    fun retry() {
        loadBoundary()
    }

    private fun send(upload: PendingUpload) {
        _state.update { it.copy(phase = CapturePhase.Uploading(upload)) }
        viewModelScope.launch {
            try {
                val summary = repository.upload(upload.photo, upload.location, upload.uploadId)
                _state.update { it.copy(phase = CapturePhase.Revealing(summary)) }
            } catch (e: ApiException) {
                val phase = if (e.code == ErrorCode.CAPTURE_NOT_PROCESSED) {
                    CapturePhase.NotProcessed(upload, captureLocationName(upload.location, zones))
                } else {
                    CapturePhase.Failed(upload)
                }
                _state.update { it.copy(phase = phase) }
            }
        }
    }

    private fun loadBoundary() {
        _state.update { it.copy(failure = null) }
        viewModelScope.launch {
            try {
                val map = repository.map()
                zones = map.zones
                boundary.value = map.boundary
                _state.update { it.copy(boundaryLoaded = true) }
            } catch (e: ApiException) {
                _state.update { it.copy(failure = failureOf(e)) }
            }
        }
    }
}
