package com.brain30.app.engine

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SeasonEngineTest {

    @Test
    fun testSeasonNameAndDaysGeneration() {
        // Mock Date: 15 January 2025
        val testDate = LocalDate(2025, 1, 15)
        val seasonState = SeasonEngine.generateSeasonState(today = testDate)

        assertEquals("Ocak Sezonu", seasonState.seasonName)
        assertEquals("2025-01", seasonState.seasonKey)
        assertEquals(15, seasonState.currentDayNumber)
        assertEquals(31, seasonState.totalDaysInMonth)
    }

    @Test
    fun testDayStatusUnlockingAndLocking() {
        // Mock Date: 5 February 2025
        val testDate = LocalDate(2025, 2, 5)
        val seasonState = SeasonEngine.generateSeasonState(today = testDate)

        // Day 1 to 5 should be AVAILABLE for play/catch-up
        for (day in 1..5) {
            val daySummary = seasonState.days.first { it.dayNumber == day }
            assertEquals(DayStatus.AVAILABLE, daySummary.status, "Day $day should be AVAILABLE")
        }

        // Day 6 to 28/30 should be LOCKED
        for (day in 6..seasonState.totalDaysInMonth) {
            val daySummary = seasonState.days.first { it.dayNumber == day }
            assertEquals(DayStatus.LOCKED, daySummary.status, "Day $day should be LOCKED")
        }
    }

    @Test
    fun testCompletedDaysStatusAndProgress() {
        val testDate = LocalDate(2025, 3, 10)
        val allGames = GameType.entries.associateWith { 100 }
        val gameScores = mapOf(
            1 to allGames,
            2 to allGames,
            3 to allGames,
            4 to allGames - GameType.PAIR_MATCH // 3 oyun günü tamamlamaz
        )

        val seasonState = SeasonEngine.generateSeasonState(
            today = testDate,
            gameScores = gameScores
        )

        assertEquals(3, seasonState.completedDaysCount)

        val day1 = seasonState.days.first { it.dayNumber == 1 }
        assertEquals(DayStatus.COMPLETED, day1.status)
        assertEquals(400, day1.score)

        val day4 = seasonState.days.first { it.dayNumber == 4 }
        assertEquals(DayStatus.AVAILABLE, day4.status)
    }

    @Test
    fun testMonthLengthsAndLastDayIsPlayable() {
        fun daysOf(date: LocalDate) = SeasonEngine.generateSeasonState(today = date).days

        assertEquals(28, daysOf(LocalDate(2026, 2, 1)).size)
        assertEquals(29, daysOf(LocalDate(2028, 2, 1)).size)
        assertEquals(30, daysOf(LocalDate(2026, 4, 1)).size)
        assertEquals(DayStatus.AVAILABLE, daysOf(LocalDate(2026, 12, 31)).last().status)
    }

    @Test
    fun testEveryDayHas4Games() {
        val testDate = LocalDate(2025, 5, 1)
        val seasonState = SeasonEngine.generateSeasonState(today = testDate)

        for (day in seasonState.days) {
            assertEquals(4, day.games.size, "Day ${day.dayNumber} must have 4 games")
            val gameTypes = day.games.map { it.gameType }
            assertTrue(gameTypes.contains(GameType.SPEED_MATH))
            assertTrue(gameTypes.contains(GameType.SQUARE_FILL))
            assertTrue(gameTypes.contains(GameType.WORD_RUSH))
            assertTrue(gameTypes.contains(GameType.PAIR_MATCH))
        }
    }
}
