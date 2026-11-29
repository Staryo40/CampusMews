package com.staryo.campusmews

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.staryo.campusmews.common.network.Connectivity
import com.staryo.campusmews.common.session.PreferencesTokenStorage
import com.staryo.campusmews.common.session.TokenStorage
import com.staryo.campusmews.di.initKoin
import org.koin.dsl.module

fun main() {
    initKoin(
        module {
            single<TokenStorage> { PreferencesTokenStorage() }
            // no cheap offline check on desktop, so a failed connection reads as the server being down
            single { Connectivity { true } }
        },
    )
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "CampusMews",
        ) {
            App()
        }
    }
}
