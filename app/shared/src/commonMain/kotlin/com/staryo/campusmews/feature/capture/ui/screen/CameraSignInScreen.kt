package com.staryo.campusmews.feature.capture.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.guest_camera_line
import campusmews.app.shared.generated.resources.guest_camera_title
import com.staryo.campusmews.common.ui.component.BlockedPage
import com.staryo.campusmews.common.ui.component.CoverStack
import com.staryo.campusmews.common.ui.component.ProviderButtons
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// the Camera tab as a guest: the sign-in cover's stack and both providers right here
// TODO: send each button to its own provider once real sign-in exists
@Composable
fun CameraSignInScreen(viewModel: SignInViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    
    BlockedPage(
        title = stringResource(Res.string.guest_camera_title),
        line = stringResource(Res.string.guest_camera_line),
        extra = {
            ProviderButtons(
                onGoogle = viewModel::signIn,
                onGitHub = viewModel::signIn,
                modifier = Modifier.padding(top = 18.dp),
                busy = state.busy,
            )
        },
    ) {
        CoverStack()
    }
}
