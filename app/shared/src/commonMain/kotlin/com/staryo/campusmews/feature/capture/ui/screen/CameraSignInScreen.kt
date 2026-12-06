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
import com.staryo.campusmews.feature.account.ui.component.SignInSupport
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

// the Camera tab as a guest: the sign-in cover's stack and both providers right here
@Composable
fun CameraSignInScreen(
    modifier: Modifier = Modifier,
    viewModel: SignInViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SignInSupport()
    BlockedPage(
        modifier = modifier,
        title = stringResource(Res.string.guest_camera_title),
        line = stringResource(Res.string.guest_camera_line),
        extra = {
            ProviderButtons(
                onSignIn = viewModel::signIn,
                modifier = Modifier.padding(top = 18.dp),
                busy = state.busy,
            )
        },
    ) {
        CoverStack()
    }
}
