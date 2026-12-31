package com.brain30.app.presentation

import com.brain30.app.TestEnvironment
import com.brain30.app.engine.DayStatus
import com.brain30.app.engine.GameType
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DayPlayViewModelTest {

    private val env = TestEnvironment()

    @AfterTest
    fun tearDown() = env.close()

    private fun DayPlayViewModel.play() = assertNotNull(state.value.play)
    private fun day(number: Int) = env.dashboardState().season!!.days.first { it.dayNumber == number }

    private fun DayPlayViewModel.solveCurrentGame() {
        when (play().gameType) {
            GameType.SPEED_MATH -> repeat(15) {
                submitAnswer(play().speedMath!!.currentQuestion!!.correctAnswer)
            }
            GameType.SQUARE_FILL -> for (cell in play().squareFill!!.grid.flatten()) {
                val current = play().squareFill!!.getCell(cell.row, cell.col)!!
                if (current.isEditable) {
                    if (!play().squareFill!!.isCellSelected(cell.row, cell.col)) selectCell(cell.row, cell.col)
                    inputLetter(cell.targetChar.toString())
                }
            }
            GameType.WORD_RUSH -> repeat(5) {
                for (char in play().wordRush!!.currentItem!!.targetWord) {
                    pickTile(play().wordRush!!.availableLetters.first { it.char == char }.id)
                }
            }
            GameType.PAIR_MATCH -> for (card in play().pairMatch!!.cards.sortedBy { it.pairId }) {
                flipCard(card.id)
            }
        }
    }

    private fun DayPlayViewModel.solveDay() = repeat(4) {
        solveCurrentGame()
        continueToNextGame()
    }

    @Test
    fun finishingFourGamesClosesAndCompletesTheDay() {
        val viewModel = env.dayPlay(31)
        assertFalse(viewModel.state.value.isClosed)
        viewModel.solveDay()

        assertTrue(viewModel.state.value.isClosed)
        assertEquals(DayStatus.COMPLETED, day(31).status)
        assertTrue(day(31).score > 0)
        assertEquals(day(31).score, env.observe(env.profile().state).value.totalScore)
    }

    @Test
    fun completedDayCannotBeReplayedEvenAfterRestart() {
        env.dayPlay(31).solveDay()
        val score = day(31).score
        env.restartApp()

        val viewModel = env.dayPlay(31)

        assertTrue(viewModel.state.value.isClosed)
        assertNull(viewModel.state.value.play)
        assertEquals(score, day(31).score)
    }

    @Test
    fun continueDoesNothingWhileGameIsUnfinished() {
        val viewModel = env.dayPlay(31)
        viewModel.continueToNextGame()
        assertEquals(GameType.SPEED_MATH, viewModel.play().gameType)
    }

    @Test
    fun scoreIsSavedBeforeContinueIsPressed() {
        env.dayPlay(31).solveCurrentGame()
        env.restartApp()

        assertTrue(day(31).score > 0)
        assertEquals(GameType.SQUARE_FILL, env.dayPlay(31).play().gameType)
    }

    @Test
    fun everyGameResumesWhereItWasLeftAndClockKeepsRunning() {
        for (type in GameType.entries) {
            var viewModel = env.dayPlay(31)
            assertEquals(type, viewModel.play().gameType)
            env.time.nowMs += 5_000
            when (type) {
                GameType.SPEED_MATH ->
                    viewModel.submitAnswer(viewModel.play().speedMath!!.currentQuestion!!.correctAnswer)
                GameType.SQUARE_FILL -> viewModel.inputLetter("Z")
                GameType.WORD_RUSH -> viewModel.pickTile(viewModel.play().wordRush!!.availableLetters.first().id)
                GameType.PAIR_MATCH -> viewModel.flipCard(viewModel.play().pairMatch!!.cards.first().id)
            }
            val before = viewModel.play()

            env.restartApp()
            viewModel = env.dayPlay(31)
            assertEquals(before, viewModel.play(), "$type kaldığı yerden sürmeli")

            env.time.nowMs += 60_000
            viewModel = env.dayPlay(31)
            val elapsed = with(viewModel.play()) {
                speedMath?.timeElapsedSeconds ?: squareFill?.timeElapsedSeconds
                    ?: wordRush?.timeElapsedSeconds ?: pairMatch?.timeElapsedSeconds
            }
            assertEquals(65, elapsed)

            when (type) {
                GameType.SPEED_MATH -> repeat(14) {
                    viewModel.submitAnswer(viewModel.play().speedMath!!.currentQuestion!!.correctAnswer)
                }
                GameType.SQUARE_FILL -> {
                    viewModel.deleteLetter()
                    viewModel.solveCurrentGame()
                }
                GameType.WORD_RUSH -> {
                    viewModel.clearTiles()
                    viewModel.solveCurrentGame()
                }
                GameType.PAIR_MATCH -> Unit
            }
        }
    }

    @Test
    fun onlyDaysUpToTodayInThisMonthCanBePlayed() {
        env.time.today = LocalDate(2026, 12, 10)

        assertTrue(env.dayPlay(11).state.value.isClosed)
        assertTrue(env.dayPlay(3, seasonKey = "2026-11").state.value.isClosed)
        assertEquals(3, env.dayPlay(3).play().dayNumber)
    }

    @Test
    fun gameLeftOpenAtMonthEndStaysInItsOwnSeason() {
        val viewModel = env.dayPlay(31)
        env.time.today = LocalDate(2027, 1, 1)
        viewModel.solveCurrentGame()

        assertEquals("2027-01", env.dashboardState().season!!.seasonKey)
        assertEquals(0, day(1).score)
        assertTrue(env.observe(env.profile().state).value.totalScore > 0)
    }
}
