package com.brain30.app.content

import com.brain30.app.game.speedmath.MathQuestion
import kotlin.random.Random

internal class MathQuestionGenerator(private val random: Random) {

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
