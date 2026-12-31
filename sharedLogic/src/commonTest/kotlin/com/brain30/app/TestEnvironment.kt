package com.brain30.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.brain30.app.content.GeneratedContentProvider
import com.brain30.app.play.DataStorePlayRecordRepository
import com.brain30.app.presentation.DashboardUiState
import com.brain30.app.presentation.DashboardViewModel
import com.brain30.app.presentation.DayPlayViewModel
import com.brain30.app.presentation.OnboardingViewModel
import com.brain30.app.presentation.ProfileViewModel
import com.brain30.app.presentation.RootViewModel
import com.brain30.app.profile.PlayerProfileRepository
import com.brain30.app.time.TimeProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class InMemoryDataStore : DataStore<Preferences> {
    override val data = MutableStateFlow(emptyPreferences())
    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
        transform(data.value).also { data.value = it }
}

class FakeTimeProvider(var today: LocalDate) : TimeProvider {
    var nowMs = 1_000_000L
    override fun nowMs() = nowMs
    override fun today() = today
}

/** Coroutine'ler Unconfined çalıştığı için her çağrının sonucu hemen okunabilir. */
class TestEnvironment(today: LocalDate = LocalDate(2026, 12, 31)) {
    val time = FakeTimeProvider(today)
    private val dataStore = InMemoryDataStore()
    private val scopes = mutableListOf<CoroutineScope>()

    lateinit var profiles: PlayerProfileRepository
        private set
    lateinit var records: DataStorePlayRecordRepository
        private set

    init {
        restartApp()
    }

    /** Uygulamanın kapatılıp yeniden açılması: bellek gider, disk kalır. */
    fun restartApp() {
        close()
        profiles = PlayerProfileRepository(dataStore)
        records = DataStorePlayRecordRepository(dataStore, newScope())
    }

    fun close() {
        scopes.forEach { it.cancel() }
        scopes.clear()
    }

    fun newScope() = CoroutineScope(Dispatchers.Unconfined + Job()).also { scopes += it }

    fun dayPlay(day: Int, seasonKey: String = "2026-12") =
        DayPlayViewModel(seasonKey, day, records, GeneratedContentProvider(), time, newScope())

    fun root() = RootViewModel(profiles, newScope())
    fun onboarding() = OnboardingViewModel(profiles, newScope())
    fun dashboard() = DashboardViewModel(profiles, records, time, newScope())
    fun profile() = ProfileViewModel(profiles, records, time, newScope())

    /** Ekranın açık olmasını temsil eder; state ancak dinlenirken güncellenir. */
    fun <T> observe(state: StateFlow<T>): StateFlow<T> {
        newScope().launch { state.collect {} }
        return state
    }

    fun dashboardState(): DashboardUiState = observe(dashboard().state).value
}
