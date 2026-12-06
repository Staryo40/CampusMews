package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.waiting_back_held
import com.staryo.campusmews.common.location.rememberTurnOnLocation
import com.staryo.campusmews.common.ui.component.LocalToasts
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import com.staryo.campusmews.feature.account.ui.component.SignInSupport
import com.staryo.campusmews.feature.capture.SummaryFrom
import com.staryo.campusmews.feature.capture.data.DemoPhoto
import com.staryo.campusmews.feature.capture.data.loadDemoPhotos
import com.staryo.campusmews.feature.capture.presentation.CapturePhase
import com.staryo.campusmews.feature.capture.presentation.CaptureViewModel
import com.staryo.campusmews.feature.capture.ui.component.CameraAccess
import com.staryo.campusmews.feature.capture.ui.component.CameraBlockedPage
import com.staryo.campusmews.feature.capture.ui.component.CameraOverlay
import com.staryo.campusmews.feature.capture.ui.component.CameraPermissionPage
import com.staryo.campusmews.feature.capture.ui.component.DemoPickerSheet
import com.staryo.campusmews.feature.capture.ui.component.NoCameraPage
import com.staryo.campusmews.feature.capture.ui.component.NotProcessedPage
import com.staryo.campusmews.feature.capture.ui.component.RevealPage
import com.staryo.campusmews.feature.capture.ui.component.WaitingPage
import com.staryo.campusmews.feature.capture.ui.component.rememberLiveCamera
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

@Composable
fun CameraScreen(
    onOpenCapture: (Uuid, SummaryFrom) -> Unit,
    onOpenMap: () -> Unit,
    onBrowseCats: () -> Unit,
    onFullScreen: (Boolean) -> Unit,
    viewModel: CaptureViewModel = koinViewModel(),
    signInViewModel: SignInViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val signIn by signInViewModel.state.collectAsStateWithLifecycle()
    val toasts = LocalToasts.current
    val scope = rememberCoroutineScope()
    val backHeld = stringResource(Res.string.waiting_back_held)
    val demoPhotos by produceState(emptyList<DemoPhoto>()) { value = loadDemoPhotos() }
    var picking by remember { mutableStateOf(false) }
    val turnOnLocation = rememberTurnOnLocation()
    // waiting, couldn't send, couldn't process and the reveal take the whole screen
    val fullScreen = state.phase != CapturePhase.Ready
    val block = state.block
    val camera = rememberLiveCamera(active = state.phase == CapturePhase.Ready && !(state.showsBlockedPage && block != null))
    var shooting by remember { mutableStateOf(false) }
    val openCapture by rememberUpdatedState(onOpenCapture)
    val setFullScreen by rememberUpdatedState(onFullScreen)

    LaunchedEffect(camera, state.flash) { camera?.useFlash(state.flash) }
    LaunchedEffect(viewModel) {
        viewModel.revealed.collect { openCapture(it, SummaryFrom.Reveal) }
    }
    DisposableEffect(viewModel) {
        onDispose { viewModel.leaveReveal() }
    }
    DisposableEffect(fullScreen) {
        setFullScreen(fullScreen)
        onDispose { setFullScreen(false) }
    }

    // the device comes before the location: nothing fixes a missing camera
    if (camera?.access == CameraAccess.NoCamera) {
        NoCameraPage()

        return
    }
    if (state.showsBlockedPage && block != null) {
        CameraBlockedPage(block, onOpenMap, onBrowseCats, onTurnOnLocation = turnOnLocation)

        return
    }
    // Back is held while the photo is checked
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = state.phase is CapturePhase.Uploading) {
        scope.launch { toasts.showSnackbar(backHeld) }
    }
    when (val phase = state.phase) {
        is CapturePhase.Uploading -> {
            WaitingPage(
                phase.upload.photo,
                phase.placeName,
                phase.slow,
                failure = null,
                onTryAgain = {},
                onBackToCamera = {},
                onSignIn = {},
            )
            return
        }

        is CapturePhase.Failed -> {
            SignInSupport()
            WaitingPage(
                phase.upload.photo,
                phase.placeName,
                slow = false,
                failure = phase.reason,
                onTryAgain = viewModel::tryAgain,
                onBackToCamera = viewModel::backToCamera,
                onSignIn = signInViewModel::signIn,
                signingIn = signIn.busy,
            )
            return
        }

        else -> {
            Unit
        }
    }
    (state.phase as? CapturePhase.Revealing)?.let {
        RevealPage(it.summary, it.photo, viewModel::finishReveal)

        return
    }
    (state.phase as? CapturePhase.NotProcessed)?.let {
        NotProcessedPage(it.upload.photo, it.placeName, viewModel::backToCamera)

        return
    }
    if (camera?.access == CameraAccess.NotAllowed) {
        CameraPermissionPage(camera::askAgain)

        return
    }
    val pickDemo: (() -> Unit)? =
        if (state.demoPhotos == true) {
            { picking = true }
        } else {
            null
        }
    // without a live camera the shutter offers the demo photos; with one, a long press does
    CameraOverlay(
        state = state,
        onOpenMap = onOpenMap,
        onShutter = {
            if (camera == null) {
                pickDemo?.invoke()
            } else if (!shooting) {
                shooting = true
                scope.launch {
                    camera.takePhoto()?.let(viewModel::shoot)
                    shooting = false
                }
            }
        },
        onOpenLastPhoto = { state.lastShot?.let { onOpenCapture(it.captureId, SummaryFrom.Camera) } },
        onCycleFlash = viewModel::cycleFlash,
        onCycleDetectionMode = viewModel::cycleDetectionMode,
        preview = camera?.let { live -> { modifier -> live.Preview(modifier) } },
        starting = camera?.access == CameraAccess.Starting,
        onShutterLong = pickDemo.takeIf { camera != null },
        onDemoPhotos = pickDemo.takeIf { camera != null },
        phoneOnly = camera == null && state.demoPhotos == false,
        seen = camera?.seen,
    )
    DemoPickerSheet(
        visible = picking,
        photos = demoPhotos,
        onPick = {
            picking = false
            viewModel.shootDemo(it)
        },
        onDismiss = { picking = false },
    )
}
