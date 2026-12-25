package com.brain30.app.engine

import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

enum class DayStatus {
    LOCKED,      // Future day (> today)
    AVAILABLE,   // Today or past day not completed (Catch-up allowed)
    COMPLETED    // Day finished
}

enum class GameType(
    val displayName: String,
    val emoji: String,
    val description: String
) {
    SPEED_MATH("SpeedMath", "🧮", "15 soruluk hızlı zihinsel matematik serisi"),
    SQUARE_FILL("SquareFill", "🔲", "Birbirine bağlı 6 kelimelik mini kare bulmaca"),
    WORD_RUSH("WordRush", "🔤", "Karışık harflerden 5 anlamlı kelime türetme"),
    PAIR_MATCH("PairMatch", "🎴", "4x4 kapalı hafıza kartlarını eşleştirme")
}

data class DayGame(
    val gameType: GameType,
    val isCompleted: Boolean = false
)

data class DaySummary(
    val dayNumber: Int,
    val dateFormatted: String,
    val status: DayStatus,
    val games: List<DayGame>
)

data class SeasonState(
    val seasonName: String,         // e.g. "Ocak Sezonu" / "Şubat Sezonu"
    val seasonKey: String,          // e.g. "2025-01"
    val currentDayNumber: Int,      // e.g. 15 (if today is 15th)
    val totalDaysInMonth: Int,      // e.g. 30 (or 31/28 depending on month, standard max 30)
    val completedDaysCount: Int,    // e.g. 5
    val days: List<DaySummary>
)

object SeasonEngine {
    private val TURKISH_MONTHS = arrayOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
    )

    fun getMonthName(monthNumber: Int): String {
        return if (monthNumber in 1..12) TURKISH_MONTHS[monthNumber - 1] else "Sezon"
    }

    fun getSeasonKey(year: Int, monthNumber: Int): String {
        val monthStr = if (monthNumber < 10) "0$monthNumber" else "$monthNumber"
        return "$year-$monthStr"
    }

    fun getCurrentToday(): LocalDate {
        return Clock.System.todayIn(TimeZone.currentSystemDefault())
    }

    fun generateSeasonState(
        today: LocalDate = getCurrentToday(),
        completedDays: Set<Int> = emptySet(),
        completedDayGamesMap: Map<Int, Set<GameType>> = emptyMap()
    ): SeasonState {
        val year = today.year
        val monthNumber = today.monthNumber
        val seasonName = "${getMonthName(monthNumber)} Sezonu"
        val seasonKey = getSeasonKey(year, monthNumber)
        val currentDayNumber = today.dayOfMonth

        val totalDaysInMonth = minOf(30, getDaysInMonth(year, monthNumber))

        val daysList = (1..totalDaysInMonth).map { dayNum ->
            val isCompleted = completedDays.contains(dayNum)
            val status = when {
                isCompleted -> DayStatus.COMPLETED
                dayNum <= currentDayNumber -> DayStatus.AVAILABLE
                else -> DayStatus.LOCKED
            }

            val completedGames = completedDayGamesMap[dayNum] ?: emptySet()
            val dayGames = GameType.entries.map { type ->
                DayGame(
                    gameType = type,
                    isCompleted = isCompleted || completedGames.contains(type)
                )
            }

            val dayStr = if (dayNum < 10) "0$dayNum" else "$dayNum"
            val monthStr = if (monthNumber < 10) "0$monthNumber" else "$monthNumber"
            val dateFormatted = "$dayStr.$monthStr.$year"

            DaySummary(
                dayNumber = dayNum,
                dateFormatted = dateFormatted,
                status = status,
                games = dayGames
            )
        }

        val completedCount = daysList.count { it.status == DayStatus.COMPLETED }

        return SeasonState(
            seasonName = seasonName,
            seasonKey = seasonKey,
            currentDayNumber = currentDayNumber,
            totalDaysInMonth = totalDaysInMonth,
            completedDaysCount = completedCount,
            days = daysList
        )
    }

    fun generateSeasonStateFromStrings(
        today: LocalDate,
        completedDays: List<String>,
        completedGamesByDay: Map<String, List<String>>
    ): SeasonState {
        val completedDaysSet = completedDays.mapNotNull { it.toIntOrNull() }.toSet()
        val gamesMap = completedGamesByDay.entries
            .mapNotNull { (dayStr, names) ->
                val day = dayStr.toIntOrNull() ?: return@mapNotNull null
                val types = names.mapNotNull { name ->
                    GameType.entries.firstOrNull { it.name == name }
                }.toSet()
                day to types
            }
            .toMap()
        return generateSeasonState(
            today = today,
            completedDays = completedDaysSet,
            completedDayGamesMap = gamesMap
        )
    }

    private fun getDaysInMonth(year: Int, monthNumber: Int): Int {
        return when (monthNumber) {
            2 -> if (isLeapYear(year)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
    }

    private fun isLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }
}
