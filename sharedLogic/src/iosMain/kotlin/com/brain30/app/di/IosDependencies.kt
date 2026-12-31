package com.brain30.app.di

import androidx.lifecycle.ViewModelStore
import com.brain30.app.presentation.BaseViewModel
import com.brain30.app.presentation.DashboardViewModel
import com.brain30.app.presentation.DayPlayViewModel
import com.brain30.app.presentation.OnboardingViewModel
import com.brain30.app.presentation.ProfileViewModel
import com.brain30.app.presentation.RootViewModel
import com.brain30.app.storage.createIosDataStore
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

/** Swift, Koin'i doğrudan kullanamaz; ViewModel'leri buradan alır. */
object IosDependencies {

    private lateinit var koin: Koin

    /** Uygulama açılırken bir kez çağrılmalıdır. */
    fun start() {
        val iosModule = module { single { createIosDataStore() } }
        koin = startKoin { modules(sharedModule, iosModule) }.koin
    }

    fun rootViewModel(): RootViewModel = koin.get()

    fun onboardingViewModel(): OnboardingViewModel = koin.get()

    fun dashboardViewModel(): DashboardViewModel = koin.get()

    fun profileViewModel(): ProfileViewModel = koin.get()

    fun dayPlayViewModel(seasonKey: String, dayNumber: Int): DayPlayViewModel =
        koin.get { parametersOf(seasonKey, dayNumber) }

    /** Android'de sistemin yaptığı kapatma işi; ekran yok olunca Swift çağırır. */
    fun dispose(viewModel: BaseViewModel) {
        ViewModelStore().apply { put("viewModel", viewModel) }.clear()
    }
}
