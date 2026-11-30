package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import campusmews.app.shared.generated.resources.Res
import com.staryo.campusmews.feature.capture.presentation.CapturePhase
import com.staryo.campusmews.feature.capture.presentation.CaptureViewModel
import com.staryo.campusmews.feature.capture.ui.component.CameraBlockedPage
import com.staryo.campusmews.feature.capture.ui.component.NotProcessedPage
import com.staryo.campusmews.feature.capture.ui.component.revealLinesOf
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

private val mockPhotos = listOf(
    "Siti" to "files/demo/siti.jpg",
    "Calico" to "files/demo/calico.jpg",
    "New cat" to "files/demo/new-cat.jpg",
    "Look-alike" to "files/demo/look-alike.jpg",
    "Family" to "files/demo/family.jpg",
)

@Composable
fun CameraScreen(
    onOpenCapture: (Uuid) -> Unit,
    onOpenMap: () -> Unit,
    onBrowseCats: () -> Unit,
    onFullScreen: (Boolean) -> Unit,
    viewModel: CaptureViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val fullScreen = state.phase is CapturePhase.NotProcessed
    
    LaunchedEffect(viewModel) {
        viewModel.revealed.collect(onOpenCapture)
    }
    DisposableEffect(fullScreen) {
        onFullScreen(fullScreen)
        onDispose { onFullScreen(false) }
    }

    val block = state.block
    if (state.phase == CapturePhase.Ready && state.boundaryLoaded && block != null) {
        // TODO: ask for location once real location exists
        CameraBlockedPage(block, onOpenMap, onBrowseCats, onTurnOnLocation = {})

        return
    }
    (state.phase as? CapturePhase.NotProcessed)?.let {
        NotProcessedPage(it.upload.photo, it.placeName, viewModel::backToCamera)

        return
    }

    Column {
        when (val phase = state.phase) {
            CapturePhase.Ready -> {
                Text("Camera")
                state.failure?.let {
                    Text(it.toString())
                    Button(onClick = viewModel::retry) { Text("Retry") }
                }
                if (!state.boundaryLoaded && state.failure == null) Text("Loading")
                mockPhotos.forEach { (label, path) ->
                    Button(
                        onClick = { scope.launch { viewModel.shoot(Res.readBytes(path)) } },
                        enabled = state.canShoot,
                    ) {
                        Text("Mock shutter: $label")
                    }
                }
            }
            is CapturePhase.Uploading -> Text("Waiting… (${phase.upload.photo.size} bytes)")
            is CapturePhase.Failed -> {
                Text("Couldn't process capture")
                Button(onClick = viewModel::backToCamera) { Text("Back") }
            }
            is CapturePhase.NotProcessed -> Unit
            is CapturePhase.Revealing -> {
                revealLinesOf(phase.summary).forEach { Text(it) }
                Button(onClick = viewModel::finishReveal) { Text("Continue") }
            }
        }
    }
}
