package com.staryo.campusmews.shell.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.account_deleted
import campusmews.app.shared.generated.resources.photo_deleted
import campusmews.app.shared.generated.resources.sign_in
import campusmews.app.shared.generated.resources.signed_out
import com.staryo.campusmews.common.ui.WindowLayout
import com.staryo.campusmews.common.ui.component.CampusToastHost
import com.staryo.campusmews.common.ui.component.LocalToasts
import com.staryo.campusmews.common.ui.windowLayout
import com.staryo.campusmews.feature.account.ui.component.RedirectSignIn
import com.staryo.campusmews.feature.account.ui.component.SignInPrompt
import com.staryo.campusmews.feature.account.ui.screen.ProfileScreen
import com.staryo.campusmews.feature.account.ui.screen.SetupScreen
import com.staryo.campusmews.feature.account.ui.screen.SignInCoverScreen
import com.staryo.campusmews.feature.capture.CaptureRoute
import com.staryo.campusmews.feature.capture.SummaryFrom
import com.staryo.campusmews.feature.capture.canCapture
import com.staryo.campusmews.feature.capture.ui.screen.CameraScreen
import com.staryo.campusmews.feature.capture.ui.screen.CameraSignInScreen
import com.staryo.campusmews.feature.capture.ui.screen.CaptureSummaryScreen
import com.staryo.campusmews.feature.capture.ui.screen.CaptureUnavailableScreen
import com.staryo.campusmews.feature.cat.CatFrom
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
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.uuid.Uuid

@Suppress("ktlint:compose:vm-forwarding-check")
@Composable
fun ShellScreen(
    viewModel: ShellViewModel,
    modifier: Modifier = Modifier,
) {
    val toasts = remember { SnackbarHostState() }
    val signedOut = stringResource(Res.string.signed_out)
    val signIn = stringResource(Res.string.sign_in)

    // you stay on the same screen as a guest; Sign in opens the cover over it
    LaunchedEffect(viewModel) {
        viewModel.sessionEnded.collect {
            // a photo mid-flight says so itself
            if (viewModel.barHidden) return@collect
            if (toasts.showSnackbar(signedOut, signIn) == SnackbarResult.ActionPerformed) viewModel.openCover()
        }
    }

    CompositionLocalProvider(LocalToasts provides toasts) {
        Box(modifier.fillMaxSize()) {
            ShellLayout(viewModel, toasts)
            viewModel.cover?.let { tab -> SignInCoverScreen(fromCamera = tab == Tab.Camera, onClose = viewModel::closeCover) }
            SetupScreen()
        }
        RedirectSignIn()
    }
}

@Suppress("ktlint:compose:vm-forwarding-check")
@Composable
private fun ShellLayout(
    viewModel: ShellViewModel,
    toasts: SnackbarHostState,
) {
    val layout = windowLayout()

    if (layout != WindowLayout.Phone) {
        Row(Modifier.fillMaxSize()) {
            if (!viewModel.barHidden) {
                SideRail(
                    selected = viewModel.selectedTab,
                    onSelect = viewModel::select,
                    isOff = { !isAvailable(it) },
                    thin = layout == WindowLayout.Landscape,
                )
            }
            Box(Modifier.weight(1f).fillMaxHeight()) {
                ShellContent(viewModel)
                CampusToastHost(toasts, Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp))
            }
        }
    } else {
        Scaffold(
            bottomBar = {
                if (!viewModel.barHidden) {
                    BottomBar(
                        selected = viewModel.selectedTab,
                        onSelect = viewModel::select,
                        isOff = { !isAvailable(it) },
                    )
                }
            },
            snackbarHost = { CampusToastHost(toasts, Modifier.padding(bottom = 12.dp)) },
        ) { padding ->
            Box(Modifier.padding(padding)) {
                ShellContent(viewModel)
            }
        }
    }
}

@Composable
private fun ShellContent(viewModel: ShellViewModel) {
    val toasts = LocalToasts.current
    val scope = rememberCoroutineScope()
    val accountDeleted = stringResource(Res.string.account_deleted)
    val photoDeleted = stringResource(Res.string.photo_deleted)
    val onPhotoDeleteFinish: () -> Unit = {
        viewModel.select(Tab.Profile)
        scope.launch { toasts.showSnackbar(photoDeleted) }
    }

    // the parked tabs are only kept, never shown: their entries sit before the visible stack's
    val entries =
        rememberDecoratedNavEntries(
            backStack = viewModel.parkedTabs + viewModel.backStack,
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
            entryProvider =
                entryProvider {
                    entry<Tab> { tab ->
                        val session by viewModel.state.collectAsStateWithLifecycle()
                        TabContent(
                            tab = tab,
                            // a photo mid-flight keeps the camera even when you're signed out
                            needsSignIn = viewModel.needsSignIn(tab, session) && !(tab == Tab.Camera && viewModel.barHidden),
                            onOpenCat = { id, from -> viewModel.open(CatRoute(id, from)) },
                            onOpenCapture = { id, from -> viewModel.open(CaptureRoute(id, from)) },
                            onOpenCatMap = { viewModel.open(CatMapRoute(it)) },
                            onSelect = viewModel::select,
                            focusZone = viewModel.focusZone,
                            onZoneFocus = viewModel::onZoneFocused,
                            onOpenZone = viewModel::openZone,
                            onLeftAccount = { deleted ->
                                viewModel.select(Tab.Collection)
                                if (deleted) scope.launch { toasts.showSnackbar(accountDeleted) }
                            },
                            onFullScreen = { viewModel.barHidden = it },
                        )
                    }
                    entry<CatRoute> {
                        CatScreen(
                            id = it.id,
                            from = it.from,
                            onBack = { viewModel.backStack.removeLastOrNull() },
                            onOpenMap = { photo -> viewModel.open(CatMapRoute(it.id, photo)) },
                            onPhotoDeleteFinish = onPhotoDeleteFinish,
                        )
                    }
                    entry<CatMapRoute> {
                        CatMapScreen(
                            catId = it.catId,
                            photoId = it.photoId,
                            // back to all cats; system back still goes to whatever opened it
                            onClose = { viewModel.select(Tab.Map) },
                            onOpenCat = { id -> viewModel.open(CatRoute(id, CatFrom.Map)) },
                            onPhotoDeleteFinish = onPhotoDeleteFinish,
                        )
                    }
                    entry<CaptureRoute> {
                        CaptureSummaryScreen(
                            captureId = it.captureId,
                            from = it.from,
                            onBack = { viewModel.backStack.removeLastOrNull() },
                            onBackToCamera = { viewModel.select(Tab.Camera) },
                            onOpenCat = { id -> viewModel.open(CatRoute(id, CatFrom.Photo)) },
                            onOpenCollection = { viewModel.select(Tab.Collection) },
                            onOpenMap = { id -> viewModel.open(CatMapRoute(id, it.captureId)) },
                            onDeleteFinish = onPhotoDeleteFinish,
                        )
                    }
                },
        )
    NavDisplay(
        entries = entries.takeLast(viewModel.backStack.size),
        onBack = { viewModel.backStack.removeLastOrNull() },
    )
}

@Composable
private fun TabContent(
    tab: Tab,
    needsSignIn: Boolean,
    onOpenCat: (Uuid, CatFrom) -> Unit,
    onOpenCapture: (Uuid, SummaryFrom) -> Unit,
    onOpenCatMap: (Uuid) -> Unit,
    onSelect: (Tab) -> Unit,
    focusZone: String?,
    onZoneFocus: () -> Unit,
    onOpenZone: (String) -> Unit,
    onLeftAccount: (deleted: Boolean) -> Unit,
    onFullScreen: (Boolean) -> Unit,
) {
    if (!isAvailable(tab)) {
        CaptureUnavailableScreen()

        return
    }
    if (needsSignIn) {
        if (tab == Tab.Camera) CameraSignInScreen() else SignInPrompt()

        return
    }
    when (tab) {
        Tab.Camera -> {
            CameraScreen(
                onOpenCapture = onOpenCapture,
                onOpenMap = { onSelect(Tab.Map) },
                onBrowseCats = { onSelect(Tab.Collection) },
                onFullScreen = onFullScreen,
            )
        }

        Tab.Collection -> {
            CollectionScreen({ onOpenCat(it, CatFrom.Collection) }, onOpenCamera = { onSelect(Tab.Camera) })
        }

        Tab.Map -> {
            MapScreen(
                onOpenCat = { onOpenCat(it, CatFrom.Map) },
                onOpenCatMap = onOpenCatMap,
                focusZone = focusZone,
                onZoneFocus = onZoneFocus,
            )
        }

        Tab.Profile -> {
            ProfileScreen(
                onOpenCapture = { onOpenCapture(it, SummaryFrom.History) },
                onOpenCamera = { onSelect(Tab.Camera) },
                onOpenZone = onOpenZone,
                onLeft = onLeftAccount,
            )
        }
    }
}

private fun isAvailable(tab: Tab): Boolean = tab != Tab.Camera || canCapture
