package com.brain30.app.ui.game.wordrush

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.brain30.app.game.wordrush.LetterTile
import com.brain30.app.game.wordrush.WordRushEngine
import com.brain30.app.game.wordrush.WordRushState
import com.brain30.app.game.wordrush.WordRushStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WordRushViewModel : ViewModel() {

    private val engine = WordRushEngine()

    private val _state = MutableStateFlow(engine.state)
    val state: StateFlow<WordRushState> = _state.asStateFlow()

    init {
        startNewGame()
    }

    fun startNewGame() {
        _state.value = engine.startNewGame(5)
        startTimer()
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (_state.value.status == WordRushStatus.PLAYING) {
                delay(1000L)
                if (_state.value.status == WordRushStatus.PLAYING) {
                    _state.value = engine.onTickSecond()
                }
            }
        }
    }

    fun selectAvailableLetter(tile: LetterTile) {
        _state.value = engine.selectAvailableLetter(tile)
    }

    fun removeSelectedLetter(tile: LetterTile) {
        _state.value = engine.removeSelectedLetter(tile)
    }

    fun shuffleAvailableLetters() {
        _state.value = engine.shuffleAvailableLetters()
    }

    fun clearSelectedLetters() {
        _state.value = engine.clearSelectedLetters()
    }
}
