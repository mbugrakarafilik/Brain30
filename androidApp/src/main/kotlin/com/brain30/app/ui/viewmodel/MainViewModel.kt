package com.brain30.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.brain30.app.engine.GameType
import com.brain30.app.engine.SeasonEngine
import com.brain30.app.engine.SeasonState
import com.brain30.app.profile.PlayerProfile
import com.brain30.app.profile.PlayerProfileRepository
import com.brain30.app.storage.createAndroidDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MainUiState {
    data object Loading : MainUiState
    data class Onboarding(val defaultName: String = "") : MainUiState
    data class Dashboard(
        val profile: PlayerProfile,
        val seasonState: SeasonState
    ) : MainUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = createAndroidDataStore(application)
    private val repository = PlayerProfileRepository(dataStore)

    private val seasonKey = SeasonEngine.getSeasonKey(
        SeasonEngine.getCurrentToday().year,
        SeasonEngine.getCurrentToday().monthNumber
    )

    val uiState: StateFlow<MainUiState> = combine(
        repository.playerProfileFlow,
        repository.getCompletedDaysFlow(seasonKey),
        repository.getCompletedGamesMapFlow(seasonKey)
    ) { profile, completedDays, completedGamesMap ->
        if (!profile.isOnboardingCompleted) {
            MainUiState.Onboarding(defaultName = profile.name)
        } else {
            val seasonState = SeasonEngine.generateSeasonState(
                completedDays = completedDays,
                completedDayGamesMap = completedGamesMap
            )
            MainUiState.Dashboard(
                profile = profile,
                seasonState = seasonState
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState.Loading
    )

    fun savePlayerName(name: String) {
        viewModelScope.launch {
            repository.savePlayerName(name)
        }
    }

    fun markGameCompleted(dayNumber: Int, gameType: GameType) {
        viewModelScope.launch {
            repository.markGameCompleted(seasonKey, dayNumber, gameType)
        }
    }
}
