package com.brain30.app.profile

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.brain30.app.engine.GameType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class PlayerProfile(
    val name: String = "",
    val isOnboardingCompleted: Boolean = false
)

class PlayerProfileRepository(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_PLAYER_NAME = stringPreferencesKey("player_name")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val playerProfileFlow: Flow<PlayerProfile> = dataStore.data.map { prefs ->
        val name = prefs[KEY_PLAYER_NAME] ?: ""
        val completed = prefs[KEY_ONBOARDING_COMPLETED] ?: name.isNotBlank()
        PlayerProfile(
            name = name,
            isOnboardingCompleted = completed
        )
    }

    suspend fun savePlayerName(name: String) {
        val trimmedName = name.trim()
        dataStore.edit { prefs ->
            prefs[KEY_PLAYER_NAME] = trimmedName
            prefs[KEY_ONBOARDING_COMPLETED] = trimmedName.isNotEmpty()
        }
    }

    suspend fun markDayCompleted(seasonKey: String, dayNumber: Int) {
        val key = stringSetPreferencesKey("completed_days_$seasonKey")
        dataStore.edit { prefs ->
            val currentSet = prefs[key] ?: emptySet()
            prefs[key] = currentSet + dayNumber.toString()
        }
    }

    fun getCompletedDaysFlow(seasonKey: String): Flow<Set<Int>> {
        val key = stringSetPreferencesKey("completed_days_$seasonKey")
        return dataStore.data.map { prefs ->
            val set = prefs[key] ?: emptySet()
            set.mapNotNull { it.toIntOrNull() }.toSet()
        }
    }

    suspend fun markGameCompleted(seasonKey: String, dayNumber: Int, gameType: GameType) {
        val key = stringSetPreferencesKey("games_${seasonKey}_day_$dayNumber")
        dataStore.edit { prefs ->
            val currentSet = prefs[key] ?: emptySet()
            prefs[key] = currentSet + gameType.name
        }
    }

    fun getCompletedGamesMapFlow(seasonKey: String): Flow<Map<Int, Set<GameType>>> {
        return dataStore.data.map { prefs ->
            val result = mutableMapOf<Int, Set<GameType>>()
            for (dayNum in 1..31) {
                val key = stringSetPreferencesKey("games_${seasonKey}_day_$dayNum")
                val set = prefs[key] ?: emptySet()
                if (set.isNotEmpty()) {
                    val gameTypes = set.mapNotNull { name ->
                        runCatching { GameType.valueOf(name) }.getOrNull()
                    }.toSet()
                    if (gameTypes.isNotEmpty()) {
                        result[dayNum] = gameTypes
                    }
                }
            }
            result
        }
    }
}
