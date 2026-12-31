package com.brain30.app.di

import android.content.Context
import com.brain30.app.storage.createAndroidDataStore
import org.koin.core.module.Module
import org.koin.dsl.module

val androidModule: Module = module {
    // Aynı dosya için ikinci bir DataStore çökmeye yol açar; bu yüzden single olmalı.
    single { createAndroidDataStore(get<Context>()) }
}
