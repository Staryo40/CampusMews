package com.staryo.catgo

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.staryo.catgo.common.session.LocalStorageTokenStorage
import com.staryo.catgo.common.session.TokenStorage
import com.staryo.catgo.di.initKoin
import org.koin.dsl.module

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin(module { single<TokenStorage> { LocalStorageTokenStorage() } })
    ComposeViewport {
        App()
    }
}