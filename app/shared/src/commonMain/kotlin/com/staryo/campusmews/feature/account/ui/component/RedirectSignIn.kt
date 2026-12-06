package com.staryo.campusmews.feature.account.ui.component

import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import campusmews.app.shared.generated.resources.Res
import campusmews.app.shared.generated.resources.sign_in_failed
import campusmews.app.shared.generated.resources.try_again
import com.staryo.campusmews.common.ui.component.LocalToasts
import com.staryo.campusmews.feature.account.data.ProviderRedirects
import com.staryo.campusmews.feature.account.presentation.SignInViewModel
import org.jetbrains.compose.resources.getString
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

// a sign-in that came back from the browser fails wherever you are; Try again asks the provider again
@Suppress("ktlint:compose:vm-forwarding-check")
@Composable
fun RedirectSignIn(
    redirects: ProviderRedirects = koinInject(),
    retry: SignInViewModel = koinViewModel(key = "redirect"),
) {
    val toasts = LocalToasts.current

    SignInSupport(retry)
    LaunchedEffect(redirects) {
        redirects.failed.collect { provider ->
            val result = toasts.showSnackbar(getString(Res.string.sign_in_failed, provider.name), getString(Res.string.try_again))
            if (result == SnackbarResult.ActionPerformed) retry.signIn(provider)
        }
    }
}
