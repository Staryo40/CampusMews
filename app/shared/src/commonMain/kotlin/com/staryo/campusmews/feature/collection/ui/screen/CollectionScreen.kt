package com.staryo.campusmews.feature.collection.ui.screen

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.staryo.campusmews.common.session.SignInProvider
import com.staryo.campusmews.common.ui.component.PaperBackground
import com.staryo.campusmews.common.ui.component.ZonesSheet
import com.staryo.campusmews.common.zone.zoneGroupsOf
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import com.staryo.campusmews.feature.account.ui.component.SignInSupport
import com.staryo.campusmews.feature.capture.canCapture
import com.staryo.campusmews.feature.collection.presentation.CollectionMode
import com.staryo.campusmews.feature.collection.presentation.CollectionUiState
import com.staryo.campusmews.feature.collection.presentation.CollectionView
import com.staryo.campusmews.feature.collection.presentation.CollectionViewModel
import com.staryo.campusmews.feature.collection.presentation.staleLast
import com.staryo.campusmews.feature.collection.ui.component.CollectionHeader
import com.staryo.campusmews.feature.collection.ui.component.EmptyMineNote
import com.staryo.campusmews.feature.collection.ui.component.GuestNote
import com.staryo.campusmews.feature.collection.ui.component.LoadFailedNote
import com.staryo.campusmews.feature.collection.ui.component.NoMatchNote
import com.staryo.campusmews.feature.collection.ui.component.PlaceRow
import com.staryo.campusmews.feature.collection.ui.component.SkeletonRow
import com.staryo.campusmews.feature.collection.ui.component.StickerRow
import com.staryo.campusmews.model.cat.CatSummary
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.uuid.Uuid

@Composable
fun CollectionScreen(
    onOpenCat: (Uuid) -> Unit,
    onOpenCamera: () -> Unit,
    viewModel: CollectionViewModel = koinViewModel(),
    signInViewModel: SignInViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val signIn by signInViewModel.state.collectAsStateWithLifecycle()
    
    LaunchedEffect(viewModel) { viewModel.onShown() }
    
    SignInSupport(signInViewModel)
    CollectionContent(
        state = state,
        onSelectMode = viewModel::selectMode,
        onToggleOnlyNotMet = viewModel::toggleOnlyNotMet,
        onApplyZones = viewModel::applyZones,
        onRemoveZone = viewModel::removeZone,
        onSelectView = viewModel::selectView,
        onRetry = viewModel::refresh,
        onOpenCat = onOpenCat,
        onOpenCamera = onOpenCamera,
        onSignIn = signInViewModel::signIn,
        signingIn = signIn.busy,
    )
}

@Composable
fun CollectionContent(
    state: CollectionUiState,
    onSelectMode: (CollectionMode) -> Unit = {},
    onToggleOnlyNotMet: () -> Unit = {},
    onApplyZones: (Set<String>) -> Unit = {},
    onRemoveZone: (String) -> Unit = {},
    onSelectView: (CollectionView) -> Unit = {},
    onRetry: () -> Unit = {},
    onOpenCat: (Uuid) -> Unit = {},
    onOpenCamera: () -> Unit = {},
    onSignIn: (SignInProvider) -> Unit = {},
    signingIn: SignInProvider? = null,
) {
    var zonesOpen by remember { mutableStateOf(false) }
    val shown = staleLast(state.shown, Clock.System.now())
    
    PaperBackground(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                CollectionHeader(state, onSelectMode, onToggleOnlyNotMet, { zonesOpen = true }, onRemoveZone, onSelectView)
                Spacer(Modifier.height(16.dp))
            }
            val mine = state.mode == CollectionMode.Mine
            when {
                state.cats.isEmpty() && state.loading -> items(3) { SkeletonRow(Modifier.padding(bottom = 14.dp)) }
                state.cats.isEmpty() && state.failure != null -> item { LoadFailedNote(onRetry) }
                mine && !state.signedIn -> item { GuestNote(onSignIn, busy = signingIn) }
                mine && state.met.isEmpty() -> item { EmptyMineNote(canCapture, onOpenCamera) }
                shown.isEmpty() && state.ticked.isNotEmpty() -> item { NoMatchNote({ onApplyZones(emptySet()) }) }
                state.view == CollectionView.Grid -> items(shown.chunked(3)) { row -> StickerRow(row, onOpenCat, Modifier.padding(bottom = 16.dp)) }
                else -> items(placesOf(state, shown)) { (zone, cats) -> PlaceRow(zone, cats, state.signedIn, onOpenCat) }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
    ZonesSheet(
        visible = zonesOpen,
        zones = state.zones,
        cats = state.inMode,
        ticked = state.ticked,
        onApply = {
            onApplyZones(it)
            zonesOpen = false
        },
        onDismiss = { zonesOpen = false },
        yourZone = state.yourZone,
    )
}

// by place: the ticked zones, or every zone with a cat shown, south to north
private fun placesOf(state: CollectionUiState, shown: List<CatSummary>) =
    zoneGroupsOf(state.zones, shown)
        .flatMap { it.zones }
        .filter { if (state.ticked.isEmpty()) it.cats > 0 else it.name in state.ticked }
        .map { zone -> zone.name to shown.filter { zone.name in it.zoneNames } }
