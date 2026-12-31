package com.brain30.app.game.speedmath

import com.brain30.app.content.GeneratedContentProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SpeedMathEngineTest {

    private val content = GeneratedContentProvider().getContent("2026-12", 31)

    @Test
    fun testQuestionsGeneration() {
        val questions = content.mathQuestions

        assertEquals(15, questions.size)
        for (q in questions) {
            assertEquals(4, q.options.size, "Question ${q.id} must have 4 options")
            assertTrue(q.options.contains(q.correctAnswer), "Options must contain correct answer")

            // Verify correctness based on operator
            val expected = when (q.operator) {
                "+" -> q.operand1 + q.operand2
                "-" -> q.operand1 - q.operand2
                "×" -> q.operand1 * q.operand2
                "÷" -> q.operand1 / q.operand2
                else -> 0
            }
            assertEquals(expected, q.correctAnswer, "Question math result must be correct")
        }
    }

    @Test
    fun testGameFlowAndScoring() {
        val engine = SpeedMathEngine()
        val state = engine.startNewGame(content.mathQuestions)

        assertEquals(SpeedMathStatus.PLAYING, state.status)
        assertEquals(0, state.currentQuestionIndex)
        assertEquals(15, state.totalQuestions)

        val firstQ = engine.state.currentQuestion
        assertNotNull(firstQ)

        // Submit correct answer
        val newState = engine.submitAnswer(firstQ.correctAnswer)
        assertEquals(1, newState.correctCount)
        assertTrue(newState.score > 0)
        assertEquals(1, newState.currentQuestionIndex)
        assertEquals(true, newState.isLastAnswerCorrect)

        // Submit wrong answer
        val secondQ = engine.state.currentQuestion
        assertNotNull(secondQ)
        val wrongAnswer = secondQ.options.first { it != secondQ.correctAnswer }
        val stateAfterWrong = engine.submitAnswer(wrongAnswer)

        assertEquals(1, stateAfterWrong.correctCount) // unchanged
        assertEquals(2, stateAfterWrong.currentQuestionIndex)
        assertEquals(false, stateAfterWrong.isLastAnswerCorrect)
    }

    @Test
    fun testGameCompletion() {
        val engine = SpeedMathEngine()
        engine.startNewGame(content.mathQuestions.take(3)) // 3 questions test

        for (i in 1..3) {
            val q = engine.state.currentQuestion
            assertNotNull(q)
            engine.submitAnswer(q.correctAnswer)
        }

        assertEquals(SpeedMathStatus.FINISHED, engine.state.status)
        assertEquals(3, engine.state.correctCount)
    }
}
