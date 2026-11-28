package com.staryo.campusmews

import android.app.Application
import com.staryo.campusmews.common.session.SharedPreferencesTokenStorage
import com.staryo.campusmews.common.session.TokenStorage
import com.staryo.campusmews.di.initKoin
import org.koin.dsl.module

class ItbCatProjectApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(module { single<TokenStorage> { SharedPreferencesTokenStorage(this@ItbCatProjectApplication) } })
    }
}
