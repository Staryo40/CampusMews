package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.waiting_back_held
import com.staryo.campusmews.common.ui.component.LocalToasts
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import com.staryo.campusmews.feature.capture.data.DemoPhoto
import com.staryo.campusmews.feature.capture.data.loadDemoPhotos
import com.staryo.campusmews.feature.capture.presentation.CapturePhase
import com.staryo.campusmews.feature.capture.presentation.CaptureViewModel
import com.staryo.campusmews.feature.capture.ui.component.CameraBlockedPage
import com.staryo.campusmews.feature.capture.ui.component.CameraOverlay
import com.staryo.campusmews.feature.capture.ui.component.DemoPickerSheet
import com.staryo.campusmews.feature.capture.ui.component.NotProcessedPage
import com.staryo.campusmews.feature.capture.ui.component.WaitingPage
import com.staryo.campusmews.feature.capture.ui.component.revealLinesOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

@Composable
fun CameraScreen(
    onOpenCapture: (Uuid) -> Unit,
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
    // waiting, couldn't send, couldn't process and the reveal take the whole screen
    val fullScreen = state.phase != CapturePhase.Ready
    
    LaunchedEffect(viewModel) {
        viewModel.revealed.collect(onOpenCapture)
    }
    DisposableEffect(fullScreen) {
        onFullScreen(fullScreen)
        onDispose { onFullScreen(false) }
    }

    val block = state.block
    if (state.showsBlockedPage && block != null) {
        // TODO: ask for location once real location exists
        CameraBlockedPage(block, onOpenMap, onBrowseCats, onTurnOnLocation = {})

        return
    }
    // Back is held while the photo is checked
    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = state.phase is CapturePhase.Uploading) {
        scope.launch { toasts.showSnackbar(backHeld) }
    }
    when (val phase = state.phase) {
        is CapturePhase.Uploading -> {
            WaitingPage(phase.upload.photo, phase.placeName, phase.slow, failure = null, onTryAgain = {}, onBackToCamera = {}, onSignIn = {})
            return
        }
        is CapturePhase.Failed -> {
            WaitingPage(
                phase.upload.photo,
                phase.placeName,
                slow = false,
                failure = phase.reason,
                onTryAgain = viewModel::tryAgain,
                onBackToCamera = viewModel::backToCamera,
                // TODO: send each button to its own provider once real sign-in exists
                onSignIn = signInViewModel::signIn,
                signingIn = signIn.busy,
            )
            return
        }
        else -> Unit
    }
    (state.phase as? CapturePhase.NotProcessed)?.let {
        NotProcessedPage(it.upload.photo, it.placeName, viewModel::backToCamera)

        return
    }
    if (state.phase == CapturePhase.Ready && state.failure == null) {
        // TODO: the shutter takes a real photo once the camera exists; until then it offers the demo photos
        CameraOverlay(
            state = state,
            onOpenMap = onOpenMap,
            onShutter = { picking = true },
            onOpenLastPhoto = { state.lastShot?.let { onOpenCapture(it.captureId) } },
            onCycleFlash = viewModel::cycleFlash,
            onCycleDetectionMode = viewModel::cycleDetectionMode,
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

        return
    }

    Column {
        when (val phase = state.phase) {
            CapturePhase.Ready -> {
                state.failure?.let {
                    Text(it.toString())
                    Button(onClick = viewModel::retry) { Text("Retry") }
                }
            }
            is CapturePhase.Uploading, is CapturePhase.Failed, is CapturePhase.NotProcessed -> Unit
            is CapturePhase.Revealing -> {
                revealLinesOf(phase.summary).forEach { Text(it) }
                Button(onClick = viewModel::finishReveal) { Text("Continue") }
            }
        }
    }
}
