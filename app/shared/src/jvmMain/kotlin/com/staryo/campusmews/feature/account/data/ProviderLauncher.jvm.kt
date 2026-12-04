package com.staryo.campusmews.feature.account.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

// TODO: real Google and GitHub sign-in here
@Composable
actual fun rememberProviderLauncher(): ProviderLauncher = remember {
    object : ProviderLauncher {
        override val target: String = "desktop"

        override suspend fun begin(request: ProviderRequest): ProviderResult = ProviderResult.Failed
    }
}
