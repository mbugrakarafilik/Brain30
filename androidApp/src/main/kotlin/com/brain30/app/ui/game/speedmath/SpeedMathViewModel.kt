package com.brain30.app.ui.game.speedmath

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brain30.app.game.speedmath.SpeedMathEngine
import com.brain30.app.game.speedmath.SpeedMathState
import com.brain30.app.game.speedmath.SpeedMathStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class SpeedMathViewModel : ViewModel() {

    private val engine = SpeedMathEngine()

    private val _state = MutableStateFlow(engine.state)
    val state: StateFlow<SpeedMathState> = _state.asStateFlow()

    init {
        startNewGame()
    }

    fun startNewGame() {
        _state.value = engine.startNewGame(15)
        startTimer()
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (_state.value.status == SpeedMathStatus.PLAYING) {
                delay(1000L.milliseconds)
                if (_state.value.status == SpeedMathStatus.PLAYING) {
                    _state.value = engine.onTickSecond()
                }
            }
        }
    }

    fun submitAnswer(option: Int) {
        _state.value = engine.submitAnswer(option)
    }
}
