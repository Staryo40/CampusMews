package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.staryo.campusmews.feature.capture.presentation.CaptureSummaryViewModel
import com.staryo.campusmews.feature.capture.ui.component.revealLineOf
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

@Composable
fun CaptureSummaryScreen(
    captureId: Uuid,
    onBackToCamera: () -> Unit,
    onOpenCat: (Uuid) -> Unit,
    onOpenCollection: () -> Unit,
    onOpenMap: (Uuid) -> Unit,
    viewModel: CaptureSummaryViewModel = koinViewModel { parametersOf(captureId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.verticalScroll(rememberScrollState())) {
        if (state.loading) Text("Loading")
        state.failure?.let { Text(it.toString()) }
        state.main?.let { main ->
            Text(revealLineOf(main))
            Text(main.cat.displayName)
            state.summary?.let { Text(it.locationName) }
            Button(onClick = { onOpenMap(main.cat.id) }) { Text("Map") }
            Button(onClick = { onOpenCat(main.cat.id) }) { Text("See profile") }
        }
        state.others.forEach { other ->
            Text(revealLineOf(other), Modifier.clickable { viewModel.selectMain(other.cat.id) })
        }
        Button(onClick = onBackToCamera) { Text("Back to capturing") }
        Button(onClick = onOpenCollection) { Text("See collection") }
    }
}
