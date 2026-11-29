package com.staryo.campusmews.shell.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.staryo.campusmews.common.ui.isWide
import com.staryo.campusmews.feature.account.ui.component.SignInPrompt
import com.staryo.campusmews.feature.account.ui.screen.ProfileScreen
import com.staryo.campusmews.feature.capture.CaptureRoute
import com.staryo.campusmews.feature.capture.canCapture
import com.staryo.campusmews.feature.capture.ui.screen.CameraScreen
import com.staryo.campusmews.feature.capture.ui.screen.CaptureSummaryScreen
import com.staryo.campusmews.feature.capture.ui.screen.CaptureUnavailableScreen
import com.staryo.campusmews.feature.cat.CatRoute
import com.staryo.campusmews.feature.cat.ui.screen.CatScreen
import com.staryo.campusmews.feature.collection.ui.screen.CollectionScreen
import com.staryo.campusmews.feature.map.CatMapRoute
import com.staryo.campusmews.feature.map.ui.screen.CatMapScreen
import com.staryo.campusmews.feature.map.ui.screen.MapScreen
import com.staryo.campusmews.shell.Tab
import com.staryo.campusmews.shell.presentation.ShellViewModel
import com.staryo.campusmews.shell.ui.component.BottomBar
import com.staryo.campusmews.shell.ui.component.SideRail
import kotlin.uuid.Uuid

@Composable
fun ShellScreen(viewModel: ShellViewModel) {
    if (isWide()) {
        Row(Modifier.fillMaxSize()) {
            SideRail(
                selected = viewModel.selectedTab,
                onSelect = viewModel::select,
                isOff = { !isAvailable(it) },
            )
            Box(Modifier.weight(1f).fillMaxHeight()) {
                ShellContent(viewModel)
            }
        }
    } else {
        Scaffold(
            bottomBar = {
                BottomBar(
                    selected = viewModel.selectedTab,
                    onSelect = viewModel::select,
                    isOff = { !isAvailable(it) },
                )
            },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                ShellContent(viewModel)
            }
        }
    }
}

@Composable
private fun ShellContent(viewModel: ShellViewModel) {
    NavDisplay(
        backStack = viewModel.backStack,
        onBack = { viewModel.backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Tab> { tab ->
                TabContent(
                    tab = tab,
                    needsSignIn = viewModel.needsSignIn(tab),
                    onOpenCat = { viewModel.open(CatRoute(it)) },
                    onOpenCapture = { viewModel.open(CaptureRoute(it)) },
                )
            }
            entry<CatRoute> { CatScreen(it.id, onOpenMap = { viewModel.open(CatMapRoute(it.id)) }) }
            // TODO: open the full-size photo once its screen exists
            entry<CatMapRoute> { CatMapScreen(it.catId, onOpenPhoto = {}) }
            entry<CaptureRoute> {
                CaptureSummaryScreen(
                    captureId = it.captureId,
                    onBackToCamera = { viewModel.select(Tab.Camera) },
                    onOpenCat = { id -> viewModel.open(CatRoute(id)) },
                    onOpenCollection = { viewModel.select(Tab.Collection) },
                    onOpenMap = { id -> viewModel.open(CatMapRoute(id)) },
                )
            }
        },
    )
}

@Composable
private fun TabContent(
    tab: Tab,
    needsSignIn: Boolean,
    onOpenCat: (Uuid) -> Unit,
    onOpenCapture: (Uuid) -> Unit,
) {
    if (!isAvailable(tab)) {
        CaptureUnavailableScreen()

        return
    }
    if (needsSignIn) {
        SignInPrompt()

        return
    }
    when (tab) {
        Tab.Camera -> CameraScreen(onOpenCapture)
        Tab.Collection -> CollectionScreen(onOpenCat, onOpenCapture)
        Tab.Map -> MapScreen(onOpenCat)
        Tab.Profile -> ProfileScreen()
    }
}

private fun isAvailable(tab: Tab): Boolean = tab != Tab.Camera || canCapture
