package com.brain30.app.presentation

import com.brain30.app.profile.PlayerProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

enum class RootScreen { LOADING, ONBOARDING, HOME }

class RootViewModel(
    profileRepository: PlayerProfileRepository,
    scope: CoroutineScope
) : BaseViewModel(scope) {

    val state: StateFlow<RootScreen> = profileRepository.playerProfileFlow
        .map { if (it.isOnboardingCompleted) RootScreen.HOME else RootScreen.ONBOARDING }
        .asState(RootScreen.LOADING)
}
