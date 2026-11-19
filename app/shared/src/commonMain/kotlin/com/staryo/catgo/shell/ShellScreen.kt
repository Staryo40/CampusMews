package com.staryo.catgo.shell

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.staryo.catgo.feature.account.ui.ProfileScreen
import com.staryo.catgo.feature.account.ui.SignInPrompt
import com.staryo.catgo.feature.capture.canCapture
import com.staryo.catgo.feature.capture.ui.CameraScreen
import com.staryo.catgo.feature.capture.ui.CaptureUnavailableScreen
import com.staryo.catgo.feature.cat.CatRoute
import com.staryo.catgo.feature.cat.ui.CatScreen
import com.staryo.catgo.feature.collection.ui.CollectionScreen
import com.staryo.catgo.feature.map.CatMapRoute
import com.staryo.catgo.feature.map.ui.CatMapScreen
import com.staryo.catgo.feature.map.ui.MapScreen
import kotlin.uuid.Uuid

@Composable
fun ShellScreen(viewModel: ShellViewModel) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == viewModel.selectedTab,
                        onClick = { viewModel.select(tab) },
                        icon = {},
                        label = { Text(tab.name, color = if (isAvailable(tab)) Color.Unspecified else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            NavDisplay(
                backStack = viewModel.backStack,
                onBack = { viewModel.backStack.removeLastOrNull() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<Tab> { tab ->
                        TabContent(tab, viewModel.needsSignIn(tab), onOpenCat = { viewModel.open(CatRoute(it)) })
                    }
                    entry<CatRoute> { CatScreen(it.id, onOpenMap = { viewModel.open(CatMapRoute(it.id)) }) }
                    // TODO: open the full-size photo once its screen exists
                    entry<CatMapRoute> { CatMapScreen(it.catId, onOpenPhoto = {}) }
                },
            )
        }
    }
}

@Composable
private fun TabContent(tab: Tab, needsSignIn: Boolean, onOpenCat: (Uuid) -> Unit) {
    if (!isAvailable(tab)) {
        CaptureUnavailableScreen()

        return
    }
    if (needsSignIn) {
        SignInPrompt()

        return
    }
    when (tab) {
        // TODO: open the capture summary once its route exists
        Tab.Camera -> CameraScreen(onOpenCapture = {})
        Tab.Collection -> CollectionScreen(onOpenCat)
        Tab.Map -> MapScreen(onOpenCat)
        Tab.Profile -> ProfileScreen()
    }
}

private fun isAvailable(tab: Tab): Boolean = tab != Tab.Camera || canCapture
