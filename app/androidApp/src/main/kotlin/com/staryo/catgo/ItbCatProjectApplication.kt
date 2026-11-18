package com.staryo.catgo

import android.app.Application
import com.staryo.catgo.di.initKoin

class ItbCatProjectApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
