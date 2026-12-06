package com.staryo.campusmews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.staryo.campusmews.common.location.FixedLocationSource
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.Connectivity
import com.staryo.campusmews.common.session.PreferencesTokenStorage
import com.staryo.campusmews.common.session.SignupStore
import com.staryo.campusmews.common.session.TokenStorage
import com.staryo.campusmews.di.initKoin
import com.staryo.campusmews.feature.account.data.ProviderRedirects
import com.staryo.campusmews.feature.capture.data.CameraPrefs
import com.staryo.campusmews.feature.capture.data.PreferencesCameraPrefs
import org.jetbrains.skia.Image
import org.koin.dsl.module

fun main() {
    initKoin(
        module {
            single<TokenStorage> { PreferencesTokenStorage() }
            single { SignupStore(PreferencesTokenStorage(key = "signup")) }
            single { ProviderRedirects(PreferencesTokenStorage(key = "pending_sign_in"), get()) }
            // no cheap offline check on desktop, so a failed connection reads as the server being down
            single { Connectivity { true } }
            single<CameraPrefs> { PreferencesCameraPrefs() }
            // a desktop never knows where it is
            single<LocationSource> { FixedLocationSource(LocationFix.Off) }
        },
    )
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "CampusMews",
            icon = appIcon(),
        ) {
            App()
        }
    }
}

@Composable
private fun appIcon(): Painter =
    remember {
        val bytes = object {}.javaClass.getResourceAsStream("/icon.png")!!.use { it.readAllBytes() }
        BitmapPainter(Image.makeFromEncoded(bytes).toComposeImageBitmap())
    }
