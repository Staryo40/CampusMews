package com.staryo.campusmews.feature.map.ui.screen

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
import com.staryo.campusmews.feature.map.presentation.CatMapViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

@Composable
fun CatMapScreen(
    catId: Uuid,
    onOpenPhoto: (Uuid) -> Unit,
    viewModel: CatMapViewModel = koinViewModel { parametersOf(catId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.verticalScroll(rememberScrollState())) {
        Text("Map of ${state.detail?.cat?.displayName.orEmpty()}")
        if (state.loading) Text("Loading")
        state.failure?.let { Text(it.toString()) }
        Button(onClick = viewModel::toggleZones) {
            Text(if (state.showZones) "Hide zones" else "Show zones")
        }
        state.detail?.photos?.forEach { photo ->
            Text(
                "${photo.takenAt} at ${photo.location.lat}, ${photo.location.lon}",
                Modifier.clickable { viewModel.selectPhoto(photo.captureId) },
            )
            if (photo.captureId == state.selectedPhoto) {
                Button(onClick = { onOpenPhoto(photo.captureId) }) {
                    Text("Open photo")
                }
            }
        }
    }
}
