package com.brain30.app.profile

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class PlayerProfile(
    val name: String = "",
    val slogan: String = "Zihin Şampiyonu 🧠",
    val isOnboardingCompleted: Boolean = false
)

class PlayerProfileRepository(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_PLAYER_NAME = stringPreferencesKey("player_name")
        private val KEY_SLOGAN = stringPreferencesKey("player_slogan")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val playerProfileFlow: Flow<PlayerProfile> = dataStore.data.map { prefs ->
        val name = prefs[KEY_PLAYER_NAME] ?: ""
        val slogan = prefs[KEY_SLOGAN] ?: "Zihin Şampiyonu 🧠"
        val completed = prefs[KEY_ONBOARDING_COMPLETED] ?: name.isNotBlank()

        PlayerProfile(
            name = name,
            slogan = slogan,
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

    suspend fun updateProfile(name: String, slogan: String) {
        val trimmedName = name.trim()
        val trimmedSlogan = slogan.trim()
        dataStore.edit { prefs ->
            prefs[KEY_PLAYER_NAME] = trimmedName
            prefs[KEY_SLOGAN] = if (trimmedSlogan.isEmpty()) "Zihin Şampiyonu 🧠" else trimmedSlogan
            if (trimmedName.isNotEmpty()) {
                prefs[KEY_ONBOARDING_COMPLETED] = true
            }
        }
    }
}
