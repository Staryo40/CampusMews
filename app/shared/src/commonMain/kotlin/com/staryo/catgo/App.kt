package com.staryo.catgo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.staryo.catgo.common.session.SessionState
import com.staryo.catgo.feature.account.ui.screen.UsernameScreen
import com.staryo.catgo.shell.OfflineScreen
import com.staryo.catgo.shell.ShellScreen
import com.staryo.catgo.shell.ShellViewModel
import com.staryo.catgo.shell.SplashScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App() {
    val viewModel = koinViewModel<ShellViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    MaterialTheme {
        when (state) {
            SessionState.Restoring -> SplashScreen()
            SessionState.Offline -> OfflineScreen(onRetry = viewModel::retry)
            is SessionState.NeedsUsername -> UsernameScreen()
            SessionState.Guest, is SessionState.SignedIn -> ShellScreen(viewModel)
        }
    }
}
