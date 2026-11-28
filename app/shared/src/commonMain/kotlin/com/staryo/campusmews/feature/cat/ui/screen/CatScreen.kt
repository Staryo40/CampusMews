package com.staryo.campusmews.feature.cat.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.staryo.campusmews.feature.cat.presentation.CatViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.Uuid

@Composable
fun CatScreen(
    id: Uuid,
    onOpenMap: () -> Unit,
    viewModel: CatViewModel = koinViewModel { parametersOf(id) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.verticalScroll(rememberScrollState())) {
        if (state.loading) Text("Loading")
        
        state.failure?.let { Text(it.toString()) }
        state.detail?.let { detail ->
            val cat = detail.cat
            Text(cat.displayName)
            Text("Last seen ${cat.lastSeenAt}")
            cat.caughtByMe?.let { Text(if (it) "Caught" else "Not caught yet") }
            Text("Zones: ${cat.zoneNames.joinToString()}")
            Text("${detail.photos.size} photos")
            Button(onClick = onOpenMap) {
                Text("Map")
            }
        }
    }
}
