package com.staryo.campusmews

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import com.staryo.campusmews.common.network.BrowserConnectivity
import com.staryo.campusmews.common.network.Connectivity
import com.staryo.campusmews.common.session.LocalStorageTokenStorage
import com.staryo.campusmews.common.session.SignupStore
import com.staryo.campusmews.common.session.TokenStorage
import com.staryo.campusmews.di.initKoin
import com.staryo.campusmews.feature.account.data.LocationAskStore
import com.staryo.campusmews.feature.account.data.ProviderRedirects
import com.staryo.campusmews.feature.account.data.takeProviderAnswer
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import com.staryo.campusmews.feature.capture.data.CameraPrefs
import com.staryo.campusmews.feature.capture.data.LocalStorageCameraPrefs

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initKoin(
        module {
            single<TokenStorage> { LocalStorageTokenStorage() }
            single { SignupStore(LocalStorageTokenStorage("itbcatproject.signup")) }
            single { LocationAskStore(LocalStorageTokenStorage("itbcatproject.location_ask")) }
            single { ProviderRedirects(LocalStorageTokenStorage("itbcatproject.pending_sign_in"), get()) }
            single<Connectivity> { BrowserConnectivity() }
            single<CameraPrefs> { LocalStorageCameraPrefs() }
        },
    )
    takeProviderAnswer(KoinPlatform.getKoin().get())
    ComposeViewport {
        App()
    }
}