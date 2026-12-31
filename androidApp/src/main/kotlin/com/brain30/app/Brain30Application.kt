package com.brain30.app

import android.app.Application
import com.brain30.app.di.androidModule
import com.brain30.app.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class Brain30Application : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@Brain30Application)
            modules(sharedModule, androidModule)
        }
    }
}
