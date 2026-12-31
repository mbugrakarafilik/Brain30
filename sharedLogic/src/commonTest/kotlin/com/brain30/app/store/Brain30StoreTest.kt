package com.brain30.app.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.brain30.app.engine.DayStatus
import com.brain30.app.engine.GameType
import com.brain30.app.profile.PlayerProfileRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Brain30StoreTest {

    private class InMemoryDataStore : DataStore<Preferences> {
        override val data = MutableStateFlow(emptyPreferences())
        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            transform(data.value).also { data.value = it }
    }

    private val dataStore = InMemoryDataStore()
    private val scopes = mutableListOf<CoroutineScope>()
    private var nowMs = 1_000_000L
    private var today = LocalDate(2026, 12, 31)

    /** Her çağrı, uygulamanın kapatılıp yeniden açılmasını temsil eder. */
    private fun launchApp(): Brain30Store {
        scopes.forEach { it.cancel() }
        val scope = CoroutineScope(Dispatchers.Unconfined + Job()).also { scopes += it }
        return Brain30Store(
            repository = PlayerProfileRepository(dataStore),
            scope = scope,
            nowMs = { nowMs },
            today = { today }
        )
    }

    @AfterTest
    fun tearDown() = scopes.forEach { it.cancel() }

    private fun Brain30Store.play() = assertNotNull(state.value.play)
    private fun Brain30Store.day(number: Int) = state.value.season!!.days.first { it.dayNumber == number }

    private fun Brain30Store.solveCurrentGame() {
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

    private fun Brain30Store.solveDay(number: Int) {
        openDay(number)
        repeat(4) {
            solveCurrentGame()
            continueToNextGame()
        }
    }

    @Test
    fun finishingFourGamesCompletesTheDay() {
        val store = launchApp()
        store.solveDay(31)

        assertNull(store.state.value.play)
        assertEquals(DayStatus.COMPLETED, store.day(31).status)
        assertTrue(store.day(31).score > 0)
        assertEquals(store.day(31).score, store.state.value.profile.totalScore)
    }

    @Test
    fun completedDayCannotBeReplayedEvenAfterRestart() {
        launchApp().solveDay(31)
        val store = launchApp()
        val score = store.state.value.profile.totalScore

        store.openDay(31)

        assertNull(store.state.value.play)
        assertEquals(DayStatus.COMPLETED, store.day(31).status)
        assertEquals(score, store.state.value.profile.totalScore)
    }

    @Test
    fun scoreIsSavedBeforeContinueIsPressed() {
        launchApp().apply { openDay(31); solveCurrentGame() }
        val store = launchApp()

        assertTrue(store.day(31).score > 0)
        store.openDay(31)
        assertEquals(GameType.SQUARE_FILL, store.play().gameType)
    }

    @Test
    fun everyGameResumesWhereItWasLeftAndClockKeepsRunning() {
        var store = launchApp()
        store.openDay(31)
        for (type in GameType.entries) {
            assertEquals(type, store.play().gameType)
            nowMs += 5_000
            when (type) {
                GameType.SPEED_MATH -> store.submitAnswer(store.play().speedMath!!.currentQuestion!!.correctAnswer)
                GameType.SQUARE_FILL -> store.inputLetter("Z")
                GameType.WORD_RUSH -> store.pickTile(store.play().wordRush!!.availableLetters.first().id)
                GameType.PAIR_MATCH -> store.flipCard(store.play().pairMatch!!.cards.first().id)
            }
            val before = store.play()

            store = launchApp()
            store.openDay(31)
            assertEquals(before, store.play(), "$type kaldığı yerden sürmeli")

            nowMs += 60_000
            store.closeDay()
            store.openDay(31)
            val elapsed = with(store.play()) {
                speedMath?.timeElapsedSeconds ?: squareFill?.timeElapsedSeconds
                    ?: wordRush?.timeElapsedSeconds ?: pairMatch?.timeElapsedSeconds
            }
            assertEquals(65, elapsed)

            if (type == GameType.SQUARE_FILL) store.deleteLetter()
            if (type == GameType.WORD_RUSH) store.clearTiles()
            if (type == GameType.PAIR_MATCH) break
            if (type == GameType.SPEED_MATH) {
                repeat(14) { store.submitAnswer(store.play().speedMath!!.currentQuestion!!.correctAnswer) }
            } else {
                store.solveCurrentGame()
            }
            store.continueToNextGame()
        }
    }

    @Test
    fun pastDaysArePlayableButFutureDaysAreNot() {
        today = LocalDate(2026, 12, 10)
        val store = launchApp()

        store.openDay(11)
        assertNull(store.state.value.play)

        store.openDay(3)
        assertEquals(3, store.play().dayNumber)
    }

    @Test
    fun gameLeftOpenAtMonthEndStaysInItsOwnSeason() {
        val store = launchApp()
        store.openDay(31)
        today = LocalDate(2027, 1, 1)
        store.solveCurrentGame()

        assertEquals("2027-01", store.state.value.season!!.seasonKey)
        assertEquals(0, store.day(1).score)
        assertTrue(store.state.value.profile.totalScore > 0)
    }
}
