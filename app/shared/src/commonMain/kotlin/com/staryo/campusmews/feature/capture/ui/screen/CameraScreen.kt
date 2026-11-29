package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import campusmews.app.shared.generated.resources.Res
import com.staryo.campusmews.feature.capture.presentation.CapturePhase
import com.staryo.campusmews.feature.capture.presentation.CaptureViewModel
import com.staryo.campusmews.feature.capture.presentation.ShutterBlock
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
    viewModel: CaptureViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(viewModel) {
        viewModel.revealed.collect(onOpenCapture)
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
                state.block?.let { Text(blockMessageOf(it)) }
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
            is CapturePhase.Revealing -> {
                revealLinesOf(phase.summary).forEach { Text(it) }
                Button(onClick = viewModel::finishReveal) { Text("Continue") }
            }
        }
    }
}

private fun blockMessageOf(block: ShutterBlock): String = when (block) {
    ShutterBlock.NoLocation -> "Waiting for your location"
    ShutterBlock.OutsideCampus -> "You're outside ITB"
}
