package com.example.finincecontrol.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val languageKey = stringPreferencesKey("selected_language")
    private val householdNameKey = stringPreferencesKey("household_name")
    private val seasonKey = stringPreferencesKey("selected_season")
    private val yearKey = stringPreferencesKey("selected_year")

    val selectedLanguage: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[languageKey] ?: LocaleHelper.getPersistedLanguage(context)
    }

    val householdName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[householdNameKey] ?: "रामबहादुर थारू"
    }

    val selectedSeason: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[seasonKey] ?: "धान सिजन"
    }

    val selectedYear: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[yearKey] ?: "2083"
    }

    suspend fun saveLanguage(languageTag: String) {
        LocaleHelper.persistLanguage(context, languageTag)
        context.dataStore.edit { preferences ->
            preferences[languageKey] = languageTag
        }
    }

    suspend fun saveHouseholdName(name: String) {
        context.dataStore.edit { preferences ->
            preferences[householdNameKey] = name
        }
    }

    suspend fun saveSeason(season: String) {
        context.dataStore.edit { preferences ->
            preferences[seasonKey] = season
        }
    }

    suspend fun saveYear(year: String) {
        context.dataStore.edit { preferences ->
            preferences[yearKey] = year
        }
    }
}
