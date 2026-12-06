package com.example.bakery

import android.app.Application
import com.example.bakery.di.initKoin
import org.koin.android.ext.koin.androidContext

class BakeryApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin { androidContext(this@BakeryApp) }
    }
}