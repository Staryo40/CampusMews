package com.staryo.campusmews

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.staryo.campusmews.common.network.BrowserConnectivity
import com.staryo.campusmews.common.network.Connectivity
import com.staryo.campusmews.common.session.LocalStorageTokenStorage
import com.staryo.campusmews.common.session.TokenStorage
import com.staryo.campusmews.di.initKoin
import org.koin.dsl.module

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin(
        module {
            single<TokenStorage> { LocalStorageTokenStorage() }
            single<Connectivity> { BrowserConnectivity() }
        },
    )
    ComposeViewport {
        App()
    }
}