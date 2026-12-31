package com.brain30.app.presentation

import com.brain30.app.engine.SeasonEngine
import com.brain30.app.engine.SeasonState
import com.brain30.app.play.PlayRecordRepository
import com.brain30.app.play.scoresOf
import com.brain30.app.profile.PlayerProfileRepository
import com.brain30.app.time.TimeProvider
import com.brain30.app.time.todayFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

enum class ProfileFormStatus { EDITING, NAME_MISSING, SAVED }

data class ProfileUiState(
    val playerName: String = "",
    val slogan: String = "",
    val totalScore: Int = 0,
    /** Kayıtlar yüklenene kadar null. */
    val season: SeasonState? = null,
    val formStatus: ProfileFormStatus = ProfileFormStatus.EDITING
)

class ProfileViewModel(
    private val profileRepository: PlayerProfileRepository,
    playRecordRepository: PlayRecordRepository,
    timeProvider: TimeProvider,
    scope: CoroutineScope
) : BaseViewModel(scope) {

    private val formStatus = MutableStateFlow(ProfileFormStatus.EDITING)

    val state: StateFlow<ProfileUiState> = combine(
        profileRepository.playerProfileFlow,
        playRecordRepository.records.filterNotNull(),
        timeProvider.todayFlow(),
        formStatus
    ) { profile, records, today, status ->
        ProfileUiState(
            playerName = profile.name,
            slogan = profile.slogan,
            totalScore = records.values.sumOf { it.score ?: 0 },
            season = SeasonEngine.generateSeasonState(
                today = today,
                gameScores = records.scoresOf(SeasonEngine.getSeasonKey(today.year, today.monthNumber))
            ),
            formStatus = status
        )
    }.asState(ProfileUiState())

    fun onFormEdited() {
        formStatus.value = ProfileFormStatus.EDITING
    }

    fun save(name: String, slogan: String) {
        if (name.isBlank()) {
            formStatus.value = ProfileFormStatus.NAME_MISSING
            return
        }
        scope.launch {
            profileRepository.updateProfile(name, slogan)
            formStatus.value = ProfileFormStatus.SAVED
        }
    }
}
