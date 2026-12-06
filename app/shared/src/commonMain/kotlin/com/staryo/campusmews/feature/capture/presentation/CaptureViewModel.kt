package com.staryo.campusmews.feature.capture.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.ApiException
import com.staryo.campusmews.common.network.Connectivity
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.feature.capture.data.CameraPrefs
import com.staryo.campusmews.feature.capture.data.CaptureRepository
import com.staryo.campusmews.feature.capture.data.DemoPhoto
import com.staryo.campusmews.model.map.CampusBoundary
import com.staryo.campusmews.model.map.Zone
import com.staryo.campusmews.protocol.error.ErrorCode
import com.staryo.campusmews.rule.geo.captureLocationName
import com.staryo.campusmews.rule.geo.captureZone
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

// the waiting words change after this long
private const val SLOW_AFTER_MILLIS = 8_000L
private const val REVEAL_AFTER_MILLIS = 1_500L

class CaptureViewModel(
    private val repository: CaptureRepository,
    private val locationSource: LocationSource,
    private val prefs: CameraPrefs,
    private val session: Session,
    private val connectivity: Connectivity,
) : ViewModel() {
    private val _state = MutableStateFlow(openingState())
    val state: StateFlow<CaptureUiState> = _state.asStateFlow()
    private val zones = MutableStateFlow<List<Zone>>(emptyList())
    private val _revealed = Channel<Uuid>(Channel.BUFFERED)
    private var slowTimer: Job? = null
    private var revealHandedOver = false
    val revealed: Flow<Uuid> = _revealed.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(locationSource.location, zones) { location, zones ->
                val place = (location as? LocationFix.At)?.let { captureZone(it.location, zones)?.name }
                blockAt(location) to place
            }.collect { (block, place) ->
                _state.update { it.copy(block = block, placeName = place, cameraOpen = it.cameraOpen || opensCamera(block)) }
            }
        }
        // a photo held back by a sign-out goes on its way once you're signed in again
        viewModelScope.launch {
            session.state.filterIsInstance<SessionState.SignedIn>().collect {
                val failed = _state.value.phase as? CapturePhase.Failed
                if (failed?.reason == SendFailure.SignedOut) send(failed.upload)
            }
        }
        loadZones()
        loadDemoPhotos()
    }

    fun shoot(photo: ByteArray) {
        val location = (locationSource.location.value as? LocationFix.At)?.location

        if (!_state.value.canShoot || location == null) return

        send(PendingUpload(photo, location, Uuid.random()))
    }

    // a demo photo goes with the place it was taken, wherever you are
    fun shootDemo(photo: DemoPhoto) {
        if (_state.value.phase != CapturePhase.Ready) return

        send(PendingUpload(photo.bytes, photo.location, Uuid.random()))
    }

    fun cycleDetectionMode() {
        val mode = _state.value.detectionMode.next()
        prefs.writeDetectionMode(mode.name)
        _state.update { it.copy(detectionMode = mode) }
    }

    fun cycleFlash() {
        _state.update { it.copy(flash = it.flash.next()) }
    }

    fun tryAgain() {
        val failed = _state.value.phase as? CapturePhase.Failed ?: return
        send(failed.upload)
    }

    fun finishReveal() {
        val phase = _state.value.phase as? CapturePhase.Revealing ?: return
        if (revealHandedOver) return
        revealHandedOver = true
        _revealed.trySend(phase.summary.captureId)
    }

    fun leaveReveal() {
        if (!revealHandedOver) return
        revealHandedOver = false
        _state.update { it.copy(phase = CapturePhase.Ready) }
    }

    fun backToCamera() {
        _state.update { it.copy(phase = CapturePhase.Ready) }
    }

    private fun send(upload: PendingUpload) {
        val place = captureLocationName(upload.location, zones.value)
        _state.update { it.copy(phase = CapturePhase.Uploading(upload, place)) }
        slowTimer?.cancel()
        slowTimer =
            viewModelScope.launch {
                delay(SLOW_AFTER_MILLIS)
                _state.update { state ->
                    val phase = state.phase
                    if (phase is CapturePhase.Uploading && phase.upload == upload) state.copy(phase = phase.copy(slow = true)) else state
                }
            }
        viewModelScope.launch {
            val pause = launch { delay(REVEAL_AFTER_MILLIS) }
            val phase =
                try {
                    val summary = repository.upload(upload.photo, upload.location, upload.uploadId)
                    _state.update { it.copy(lastShot = LastShot(upload.photo, summary.captureId)) }
                    CapturePhase.Revealing(summary, upload.photo)
                } catch (e: ApiException) {
                    when {
                        e.code == ErrorCode.CAPTURE_NOT_PROCESSED -> CapturePhase.NotProcessed(upload, place)
                        e.status == HttpStatusCode.Unauthorized.value -> CapturePhase.Failed(upload, place, SendFailure.SignedOut)
                        e.status == null && !connectivity.isOnline() -> CapturePhase.Failed(upload, place, SendFailure.Offline)
                        else -> CapturePhase.Failed(upload, place, SendFailure.Rejected)
                    }
                }
            if (phase is CapturePhase.Revealing) pause.join() else pause.cancel()
            slowTimer?.cancel()
            _state.update { it.copy(phase = phase) }
        }
    }

    // only names the place, so without them the camera still works
    private fun loadDemoPhotos() {
        viewModelScope.launch {
            try {
                val on = repository.demoPhotosOn()
                _state.update { it.copy(demoPhotos = on) }
            } catch (_: ApiException) {
            }
        }
    }

    private fun loadZones() {
        viewModelScope.launch {
            try {
                zones.value = repository.map().zones
            } catch (_: ApiException) {
            }
        }
    }

    // the campus outline ships with the app, so checking it never waits for the server
    private fun blockAt(fix: LocationFix): ShutterBlock? = shutterBlockOf(fix, CampusBoundary.Default)

    private fun openingState(): CaptureUiState {
        val block = blockAt(locationSource.location.value)

        return CaptureUiState(block = block, cameraOpen = opensCamera(block), detectionMode = storedDetectionMode())
    }

    private fun storedDetectionMode(): DetectionMode =
        DetectionMode.entries.firstOrNull { it.name == prefs.readDetectionMode() } ?: DetectionMode.Boxes
}
