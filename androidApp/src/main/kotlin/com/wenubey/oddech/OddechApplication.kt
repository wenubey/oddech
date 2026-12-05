package com.wenubey.oddech

import android.app.Application
import com.wenubey.oddech.widget.WidgetRefreshWorker
import org.koin.android.ext.koin.androidContext

class OddechApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(androidPlatformModule(this)) { androidContext(this@OddechApplication) }
        WidgetRefreshWorker.schedule(this)
    }
}
