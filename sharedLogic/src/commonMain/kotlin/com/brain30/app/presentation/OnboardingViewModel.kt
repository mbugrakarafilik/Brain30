package com.brain30.app.presentation

import com.brain30.app.profile.PlayerProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(val showNameError: Boolean = false)

/** İsim kaydedilince [RootViewModel] ana ekrana geçer. */
class OnboardingViewModel(
    private val profileRepository: PlayerProfileRepository,
    scope: CoroutineScope
) : BaseViewModel(scope) {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun onNameEdited() = _state.update { it.copy(showNameError = false) }

    fun submit(name: String) {
        if (name.isBlank()) {
            _state.update { it.copy(showNameError = true) }
        } else {
            scope.launch { profileRepository.savePlayerName(name) }
        }
    }
}
