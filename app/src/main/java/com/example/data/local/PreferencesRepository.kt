package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.data.model.UnitSystem
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.athlonDataStore: DataStore<Preferences> by preferencesDataStore(name = "athlon_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val UNIT_SYSTEM = stringPreferencesKey("unit_system")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ATHLETE_NAME = stringPreferencesKey("athlete_name")
        val ATHLETE_BIO = stringPreferencesKey("athlete_bio")
        val WEEKLY_DISTANCE_GOAL_KM = doublePreferencesKey("weekly_distance_goal_km")
        val WEEKLY_WORKOUTS_GOAL = intPreferencesKey("weekly_workouts_goal")
    }

    val preferencesFlow: Flow<UserPreferences> = context.athlonDataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en"),
            unitSystem = UnitSystem.fromCode(prefs[Keys.UNIT_SYSTEM] ?: "metric"),
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE] ?: "system"),
            athleteName = prefs[Keys.ATHLETE_NAME] ?: "Alex Mercer",
            athleteBio = prefs[Keys.ATHLETE_BIO] ?: "Hybrid Athlete • Strength & Endurance",
            weeklyDistanceGoalKm = prefs[Keys.WEEKLY_DISTANCE_GOAL_KM] ?: 25.0,
            weeklyWorkoutsGoal = prefs[Keys.WEEKLY_WORKOUTS_GOAL] ?: 5
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.athlonDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setUnitSystem(unitSystem: UnitSystem) {
        context.athlonDataStore.edit { it[Keys.UNIT_SYSTEM] = unitSystem.code }
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.athlonDataStore.edit { it[Keys.THEME_MODE] = themeMode.code }
    }

    suspend fun updateProfile(name: String, bio: String, distanceGoalKm: Double, workoutsGoal: Int) {
        context.athlonDataStore.edit { prefs ->
            prefs[Keys.ATHLETE_NAME] = name.trim().ifEmpty { "Athlon Athlete" }
            prefs[Keys.ATHLETE_BIO] = bio.trim()
            prefs[Keys.WEEKLY_DISTANCE_GOAL_KM] =
                if (distanceGoalKm.isFinite()) distanceGoalKm.coerceIn(1.0, 500.0) else 25.0
            prefs[Keys.WEEKLY_WORKOUTS_GOAL] = workoutsGoal.coerceIn(1, 21)
        }
    }
}
