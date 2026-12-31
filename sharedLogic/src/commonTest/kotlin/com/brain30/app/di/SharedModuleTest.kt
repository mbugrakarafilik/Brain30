package com.brain30.app.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.brain30.app.InMemoryDataStore
import com.brain30.app.presentation.DashboardViewModel
import com.brain30.app.presentation.DayPlayViewModel
import com.brain30.app.presentation.OnboardingViewModel
import com.brain30.app.presentation.ProfileViewModel
import com.brain30.app.presentation.RootViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test

class SharedModuleTest {

    /** Eksik bir bağımlılık uygulama açılınca değil, burada hata verir. Yeni ViewModel eklenince buraya da ekle. */
    @Test
    fun everyViewModelCanBeCreated() {
        val scope = CoroutineScope(Dispatchers.Unconfined + Job())
        val testModule = module {
            single<DataStore<Preferences>> { InMemoryDataStore() }
            factory<CoroutineScope> { scope }
        }
        val app = koinApplication { modules(sharedModule, testModule) }
        with(app.koin) {
            get<RootViewModel>()
            get<OnboardingViewModel>()
            get<DashboardViewModel>()
            get<ProfileViewModel>()
            get<DayPlayViewModel> { parametersOf("2026-12", 1) }
        }
        app.close()
        scope.cancel()
    }
}
