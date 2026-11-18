package com.staryo.catgo

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.staryo.catgo.di.initKoin

fun main() {
    initKoin()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "ITB Cat Application",
        ) {
            App()
        }
    }
}
