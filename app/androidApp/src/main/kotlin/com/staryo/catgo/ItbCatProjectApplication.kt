package com.staryo.catgo

import android.app.Application
import com.staryo.catgo.common.session.SharedPreferencesTokenStorage
import com.staryo.catgo.common.session.TokenStorage
import com.staryo.catgo.di.initKoin
import org.koin.dsl.module

class ItbCatProjectApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(module { single<TokenStorage> { SharedPreferencesTokenStorage(this@ItbCatProjectApplication) } })
    }
}
