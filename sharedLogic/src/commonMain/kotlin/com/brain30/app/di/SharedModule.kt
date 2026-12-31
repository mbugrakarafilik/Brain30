package com.brain30.app.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.brain30.app.content.DailyContentProvider
import com.brain30.app.content.GeneratedContentProvider
import com.brain30.app.play.DataStorePlayRecordRepository
import com.brain30.app.play.PlayRecordRepository
import com.brain30.app.presentation.DashboardViewModel
import com.brain30.app.presentation.DayPlayViewModel
import com.brain30.app.presentation.OnboardingViewModel
import com.brain30.app.presentation.ProfileViewModel
import com.brain30.app.presentation.RootViewModel
import com.brain30.app.profile.PlayerProfileRepository
import com.brain30.app.time.SystemTimeProvider
import com.brain30.app.time.TimeProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module

/** Platformun sağlaması gereken tek şey [DataStore]'dur; bkz. platform modülleri. */
val sharedModule: Module = module {
    single<TimeProvider> { SystemTimeProvider() }
    single<DailyContentProvider> { GeneratedContentProvider() }
    single { PlayerProfileRepository(get<DataStore<Preferences>>()) }
    single<PlayRecordRepository> {
        DataStorePlayRecordRepository(
            dataStore = get<DataStore<Preferences>>(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        )
    }

    // Her ViewModel kendi scope'unu alır; ViewModel kapanınca iptal edilir.
    factory<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }

    factory { RootViewModel(get(), get()) }
    factory { OnboardingViewModel(get(), get()) }
    factory { DashboardViewModel(get(), get(), get(), get()) }
    factory { ProfileViewModel(get(), get(), get(), get()) }
    factory { (seasonKey: String, dayNumber: Int) ->
        DayPlayViewModel(seasonKey, dayNumber, get(), get(), get(), get())
    }
}
