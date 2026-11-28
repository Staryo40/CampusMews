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
import com.staryo.campusmews.feature.map.presentation.CatFilter
import com.staryo.campusmews.feature.map.presentation.MapViewModel
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

@Composable
fun MapScreen(
    onOpenCat: (Uuid) -> Unit,
    viewModel: MapViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.verticalScroll(rememberScrollState())) {
        Text("Map")
        if (state.loading) Text("Loading")
        state.failure?.let { Text(it.toString()) }
        if (state.signedIn) {
            CatFilter.entries.forEach { filter ->
                Button(onClick = { viewModel.select(filter) }) {
                    Text(if (filter == state.filter) "[${filter.name}]" else filter.name)
                }
            }
        }
        Button(onClick = viewModel::toggleZones) {
            Text(if (state.showZones) "Hide zones" else "Show zones")
        }
        state.map?.zones?.forEach { zone ->
            Text(
                "${if (zone.name in state.zoneFilter) "[x]" else "[ ]"} ${zone.name}",
                Modifier.clickable { viewModel.toggleZone(zone.name) },
            )
        }
        state.pins.forEach { cat ->
            Text("${cat.displayName} at ${cat.pin.lat}, ${cat.pin.lon}", Modifier.clickable { viewModel.selectCat(cat.id) })
            if (cat.id == state.selectedCat) {
                Button(onClick = { onOpenCat(cat.id) }) {
                    Text("Open ${cat.displayName}")
                }
            }
        }
    }
}
