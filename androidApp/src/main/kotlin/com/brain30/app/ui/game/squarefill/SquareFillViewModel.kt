package com.brain30.app.ui.game.squarefill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brain30.app.game.squarefill.SquareFillEngine
import com.brain30.app.game.squarefill.SquareFillState
import com.brain30.app.game.squarefill.SquareFillStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SquareFillViewModel : ViewModel() {

    private val engine = SquareFillEngine()

    private val _state = MutableStateFlow(engine.state)
    val state: StateFlow<SquareFillState> = _state.asStateFlow()

    init {
        startNewGame()
    }

    fun startNewGame() {
        _state.value = engine.startNewGame()
        startTimer()
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (_state.value.status == SquareFillStatus.PLAYING) {
                delay(1000L)
                if (_state.value.status == SquareFillStatus.PLAYING) {
                    _state.value = engine.onTickSecond()
                }
            }
        }
    }

    fun selectCell(row: Int, col: Int) {
        _state.value = engine.selectCell(row, col)
    }

    fun inputLetter(char: Char) {
        _state.value = engine.inputLetter(char)
    }

    fun deleteLetter() {
        _state.value = engine.deleteLetter()
    }
}
