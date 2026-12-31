package com.brain30.app.game.speedmath

import com.brain30.app.engine.GameAction
import com.brain30.app.engine.GameEngine

data class MathQuestion(
    val id: Int,
    val operand1: Int,
    val operand2: Int,
    val operator: String, // "+", "-", "×", "÷"
    val correctAnswer: Int,
    val options: List<Int>
) {
    val questionText: String get() = "$operand1 $operator $operand2 = ?"
}

enum class SpeedMathStatus {
    IDLE,
    PLAYING,
    FINISHED
}

data class SpeedMathState(
    val questions: List<MathQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val score: Int = 0,
    val correctCount: Int = 0,
    val totalQuestions: Int = 15,
    val timeElapsedSeconds: Int = 0,
    val status: SpeedMathStatus = SpeedMathStatus.IDLE,
    val lastSelectedOption: Int? = null,
    val isLastAnswerCorrect: Boolean? = null
) {
    val currentQuestion: MathQuestion?
        get() = questions.getOrNull(currentQuestionIndex)
}

class SpeedMathEngine : GameEngine {
    var state: SpeedMathState = SpeedMathState()
        private set

    fun startNewGame(questions: List<MathQuestion>): SpeedMathState {
        state = SpeedMathState(
            questions = questions,
            currentQuestionIndex = 0,
            score = 0,
            correctCount = 0,
            totalQuestions = questions.size,
            timeElapsedSeconds = 0,
            status = SpeedMathStatus.PLAYING
        )
        return state
    }

    fun submitAnswer(selectedAnswer: Int): SpeedMathState {
        val currentQ = state.currentQuestion ?: return state
        if (state.status != SpeedMathStatus.PLAYING) return state

        val isCorrect = (selectedAnswer == currentQ.correctAnswer)
        val newCorrectCount = if (isCorrect) state.correctCount + 1 else state.correctCount

        // Score bonus formula: 100 base points for correct + speed bonus
        val pointsEarned = if (isCorrect) {
            100 + maxOf(0, 50 - state.timeElapsedSeconds)
        } else 0

        val newScore = state.score + pointsEarned
        val nextIndex = state.currentQuestionIndex + 1
        val isFinished = nextIndex >= state.totalQuestions

        state = state.copy(
            score = newScore,
            correctCount = newCorrectCount,
            currentQuestionIndex = if (isFinished) state.currentQuestionIndex else nextIndex,
            lastSelectedOption = selectedAnswer,
            isLastAnswerCorrect = isCorrect,
            status = if (isFinished) SpeedMathStatus.FINISHED else SpeedMathStatus.PLAYING
        )

        return state
    }

    override val isFinished: Boolean
        get() = state.status == SpeedMathStatus.FINISHED

    override val currentScore: Int
        get() = state.score

    override fun updateElapsed(seconds: Int) {
        if (state.status == SpeedMathStatus.PLAYING && seconds > state.timeElapsedSeconds) {
            state = state.copy(timeElapsedSeconds = seconds)
        }
    }

    override fun perform(action: GameAction): Boolean {
        val before = state
        when (action) {
            is GameAction.Answer -> submitAnswer(action.value)
            else -> Unit
        }
        return state !== before
    }
}
