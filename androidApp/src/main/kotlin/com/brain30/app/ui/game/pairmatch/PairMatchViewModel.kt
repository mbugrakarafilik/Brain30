package com.brain30.app.ui.game.pairmatch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brain30.app.game.pairmatch.PairMatchEngine
import com.brain30.app.game.pairmatch.PairMatchState
import com.brain30.app.game.pairmatch.PairMatchStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PairMatchViewModel : ViewModel() {

    private val engine = PairMatchEngine()

    private val _state = MutableStateFlow(engine.state)
    val state: StateFlow<PairMatchState> = _state.asStateFlow()

    init {
        startNewGame()
    }

    fun startNewGame() {
        _state.value = engine.startNewGame()
        startTimer()
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (_state.value.status == PairMatchStatus.PLAYING) {
                delay(1000L)
                if (_state.value.status == PairMatchStatus.PLAYING) {
                    _state.value = engine.onTickSecond()
                }
            }
        }
    }

    fun onCardClick(cardId: Int) {
        val newState = engine.onCardClick(cardId)
        _state.value = newState

        if (newState.isProcessingMismatch) {
            viewModelScope.launch {
                delay(800L)
                _state.value = engine.clearMismatch()
            }
        }
    }
}
