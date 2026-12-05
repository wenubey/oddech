package com.wenubey.oddech

import android.app.Application
import org.koin.android.ext.koin.androidContext

class OddechApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(androidPlatformModule(this)) { androidContext(this@OddechApplication) }
    }
}
