package com.staryo.campusmews.feature.collection.ui.screen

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
import com.staryo.campusmews.feature.account.ui.component.SignInPrompt
import com.staryo.campusmews.feature.collection.presentation.CollectionViewModel
import com.staryo.campusmews.feature.collection.presentation.GlobalFilter
import com.staryo.campusmews.model.cat.CatSummary
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.Uuid

@Composable
fun CollectionScreen(
    onOpenCat: (Uuid) -> Unit,
    onOpenCapture: (Uuid) -> Unit,
    viewModel: CollectionViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(Modifier.verticalScroll(rememberScrollState())) {
        Text("Collection")
        if (state.loading) Text("Loading")
        state.failure?.let { Text(it.toString()) }
        if (state.signedIn) {
            Text("History")
            state.history.forEach { entry ->
                Text(
                    "${entry.mainCatName}, ${entry.catCount} cats, ${entry.takenAt}",
                    Modifier.clickable { onOpenCapture(entry.captureId) },
                )
            }
            Text("Mine")
            state.personal.forEach { CatRow(it, onOpenCat) }
        } else {
            SignInPrompt()
        }
        Text("All")
        if (state.signedIn) {
            Button(onClick = { viewModel.select(nextFilter(state.filter)) }) {
                Text(state.filter.name)
            }
        }
        state.global.forEach { CatRow(it, onOpenCat) }
    }
}

@Composable
private fun CatRow(cat: CatSummary, onOpenCat: (Uuid) -> Unit) {
    Text(cat.displayName, Modifier.clickable { onOpenCat(cat.id) })
}

private fun nextFilter(filter: GlobalFilter): GlobalFilter =
    if (filter == GlobalFilter.All) GlobalFilter.NotCaught else GlobalFilter.All
