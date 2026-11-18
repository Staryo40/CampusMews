package com.staryo.catgo

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.staryo.catgo.common.session.PreferencesTokenStorage
import com.staryo.catgo.common.session.TokenStorage
import com.staryo.catgo.di.initKoin
import org.koin.dsl.module

fun main() {
    initKoin(module { single<TokenStorage> { PreferencesTokenStorage() } })
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "ITB Cat Application",
        ) {
            App()
        }
    }
}
