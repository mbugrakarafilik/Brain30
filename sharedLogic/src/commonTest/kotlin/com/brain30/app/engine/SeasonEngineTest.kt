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
        assertEquals(30, seasonState.totalDaysInMonth)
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
        val completedDays = setOf(1, 2, 3)

        val seasonState = SeasonEngine.generateSeasonState(
            today = testDate,
            completedDays = completedDays
        )

        assertEquals(3, seasonState.completedDaysCount)

        val day1 = seasonState.days.first { it.dayNumber == 1 }
        assertEquals(DayStatus.COMPLETED, day1.status)

        val day4 = seasonState.days.first { it.dayNumber == 4 }
        assertEquals(DayStatus.AVAILABLE, day4.status)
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
