package com.brain30.app.presentation

import com.brain30.app.engine.SeasonEngine
import com.brain30.app.engine.SeasonState
import com.brain30.app.play.PlayRecordRepository
import com.brain30.app.play.scoresOf
import com.brain30.app.profile.PlayerProfileRepository
import com.brain30.app.time.TimeProvider
import com.brain30.app.time.todayFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

data class DashboardUiState(
    val playerName: String = "",
    val slogan: String = "",
    /** Kayıtlar yüklenene kadar null. */
    val season: SeasonState? = null
)

class DashboardViewModel(
    profileRepository: PlayerProfileRepository,
    playRecordRepository: PlayRecordRepository,
    timeProvider: TimeProvider,
    scope: CoroutineScope
) : BaseViewModel(scope) {

    val state: StateFlow<DashboardUiState> = combine(
        profileRepository.playerProfileFlow,
        playRecordRepository.records.filterNotNull(),
        timeProvider.todayFlow()
    ) { profile, records, today ->
        DashboardUiState(
            playerName = profile.name,
            slogan = profile.slogan,
            season = SeasonEngine.generateSeasonState(
                today = today,
                gameScores = records.scoresOf(SeasonEngine.getSeasonKey(today.year, today.monthNumber))
            )
        )
    }.asState(DashboardUiState())
}
