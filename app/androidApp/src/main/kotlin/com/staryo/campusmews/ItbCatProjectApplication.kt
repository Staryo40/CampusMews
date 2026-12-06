package com.staryo.campusmews

import android.app.Application
import com.staryo.campusmews.common.location.AndroidLocationSource
import com.staryo.campusmews.common.location.FIXED_SPOT
import com.staryo.campusmews.common.location.FixedLocationSource
import com.staryo.campusmews.common.location.LocationFix
import com.staryo.campusmews.common.location.LocationSource
import com.staryo.campusmews.common.network.AndroidConnectivity
import com.staryo.campusmews.common.network.Connectivity
import com.staryo.campusmews.common.network.ServerAddress
import com.staryo.campusmews.common.session.SharedPreferencesTokenStorage
import com.staryo.campusmews.common.session.SignupStore
import com.staryo.campusmews.common.session.TokenStorage
import com.staryo.campusmews.di.initKoin
import com.staryo.campusmews.feature.account.data.LocationAskStore
import com.staryo.campusmews.feature.account.data.ProviderRedirects
import com.staryo.campusmews.feature.capture.data.CameraPrefs
import com.staryo.campusmews.feature.capture.data.SharedPreferencesCameraPrefs
import org.koin.dsl.module

class ItbCatProjectApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(
            module {
                single { ServerAddress(BuildConfig.SERVER_URL) }
                single<TokenStorage> { SharedPreferencesTokenStorage(this@ItbCatProjectApplication) }
                single { SignupStore(SharedPreferencesTokenStorage(this@ItbCatProjectApplication, "signup")) }
                single { LocationAskStore(SharedPreferencesTokenStorage(this@ItbCatProjectApplication, "location_ask")) }
                single { ProviderRedirects(SharedPreferencesTokenStorage(this@ItbCatProjectApplication, "pending_sign_in"), get()) }
                single<Connectivity> { AndroidConnectivity(this@ItbCatProjectApplication) }
                single<CameraPrefs> { SharedPreferencesCameraPrefs(this@ItbCatProjectApplication) }
                single<LocationSource> {
                    if (BuildConfig.FIXED_LOCATION) {
                        FixedLocationSource(
                            LocationFix.At(FIXED_SPOT),
                        )
                    } else {
                        AndroidLocationSource(this@ItbCatProjectApplication)
                    }
                }
            },
        )
    }
}
