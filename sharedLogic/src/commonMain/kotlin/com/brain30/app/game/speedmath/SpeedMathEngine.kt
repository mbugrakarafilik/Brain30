package com.brain30.app.game.speedmath

import kotlin.random.Random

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

class SpeedMathEngine(
    private val random: Random
) {
    constructor() : this(Random)
    var state: SpeedMathState = SpeedMathState()
        private set

    fun startNewGame(questionCount: Int = 15): SpeedMathState {
        val questions = generateQuestions(questionCount)
        state = SpeedMathState(
            questions = questions,
            currentQuestionIndex = 0,
            score = 0,
            correctCount = 0,
            totalQuestions = questionCount,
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

    fun onTickSecond(): SpeedMathState {
        if (state.status == SpeedMathStatus.PLAYING) {
            state = state.copy(timeElapsedSeconds = state.timeElapsedSeconds + 1)
        }
        return state
    }

    fun generateQuestions(count: Int = 15): List<MathQuestion> {
        return (1..count).map { index ->
            generateSingleQuestion(id = index, level = index)
        }
    }

    private fun generateSingleQuestion(id: Int, level: Int): MathQuestion {
        val operator = when {
            level <= 5 -> if (random.nextBoolean()) "+" else "-"
            level <= 10 -> when (random.nextInt(3)) {
                0 -> "+"
                1 -> "-"
                else -> "×"
            }
            else -> when (random.nextInt(4)) {
                0 -> "+"
                1 -> "-"
                2 -> "×"
                else -> "÷"
            }
        }

        var op1: Int
        var op2: Int
        var correct: Int

        when (operator) {
            "+" -> {
                val maxVal = if (level <= 5) 20 else 50
                op1 = random.nextInt(2, maxVal)
                op2 = random.nextInt(2, maxVal)
                correct = op1 + op2
            }
            "-" -> {
                val maxVal = if (level <= 5) 20 else 50
                val a = random.nextInt(5, maxVal)
                val b = random.nextInt(1, a)
                op1 = a
                op2 = b
                correct = op1 - op2
            }
            "×" -> {
                val maxVal = if (level <= 10) 10 else 14
                op1 = random.nextInt(2, maxVal)
                op2 = random.nextInt(2, maxVal)
                correct = op1 * op2
            }
            "÷" -> {
                op2 = random.nextInt(2, 12)
                correct = random.nextInt(2, 12)
                op1 = op2 * correct
            }
            else -> {
                op1 = 5
                op2 = 5
                correct = 10
            }
        }

        val optionsSet = mutableSetOf(correct)
        var attempts = 0
        while (optionsSet.size < 4 && attempts < 50) {
            attempts++
            val delta = random.nextInt(-10, 11)
            val distractor = correct + delta
            if (distractor != correct && distractor >= 0) {
                optionsSet.add(distractor)
            }
        }
        while (optionsSet.size < 4) {
            optionsSet.add(correct + optionsSet.size * 3)
        }

        return MathQuestion(
            id = id,
            operand1 = op1,
            operand2 = op2,
            operator = operator,
            correctAnswer = correct,
            options = optionsSet.toList().shuffled(random)
        )
    }
}
