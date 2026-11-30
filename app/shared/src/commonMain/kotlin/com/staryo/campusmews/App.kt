package com.staryo.campusmews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.setSingletonImageLoaderFactory
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.common.ui.image.campusImageLoader
import com.staryo.campusmews.common.ui.theme.CampusTheme
import com.staryo.campusmews.common.ui.theme.rememberFontsReady
import com.staryo.campusmews.feature.account.ui.screen.UsernameScreen
import com.staryo.campusmews.shell.presentation.ShellViewModel
import com.staryo.campusmews.shell.ui.screen.ShellScreen
import com.staryo.campusmews.shell.ui.screen.SplashScreen
import com.staryo.campusmews.shell.ui.screen.TooOldScreen
import com.staryo.campusmews.shell.ui.screen.UnreachableScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    setSingletonImageLoaderFactory(::campusImageLoader)
    val viewModel = koinViewModel<ShellViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    CampusTheme {
        val fontsReady = rememberFontsReady()
        if (!fontsReady) {
            SplashScreen(fontsReady = false)
            
            return@CampusTheme
        }
        when (state) {
            SessionState.Restoring -> SplashScreen()
            SessionState.Offline -> UnreachableScreen(offline = true, onRetry = viewModel::retry)
            SessionState.Unreachable -> UnreachableScreen(offline = false, onRetry = viewModel::retry)
            SessionState.TooOld -> TooOldScreen()
            is SessionState.NeedsUsername -> UsernameScreen()
            SessionState.Guest, is SessionState.SignedIn -> ShellScreen(viewModel)
        }
    }
}
