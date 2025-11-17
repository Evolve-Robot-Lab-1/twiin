package com.evolve.twiin.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "twiin_settings")

@Singleton
class SettingsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val API_KEY = stringPreferencesKey("api_key")
        val AI_PROVIDER = stringPreferencesKey("ai_provider") // "openai", "local", etc.
        val AUTO_SUGGEST_ENABLED = booleanPreferencesKey("auto_suggest_enabled")
        val CONTEXT_READING_ENABLED = booleanPreferencesKey("context_reading_enabled")
        val LEARNING_ENABLED = booleanPreferencesKey("learning_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val SUGGESTION_DELAY_MS = stringPreferencesKey("suggestion_delay_ms")
        val MAX_SUGGESTIONS = stringPreferencesKey("max_suggestions")
    }

    val apiKey: Flow<String> = dataStore.data.map { it[API_KEY] ?: "" }
    val aiProvider: Flow<String> = dataStore.data.map { it[AI_PROVIDER] ?: "openai" }
    val autoSuggestEnabled: Flow<Boolean> = dataStore.data.map { it[AUTO_SUGGEST_ENABLED] ?: true }
    val contextReadingEnabled: Flow<Boolean> = dataStore.data.map { it[CONTEXT_READING_ENABLED] ?: false }
    val learningEnabled: Flow<Boolean> = dataStore.data.map { it[LEARNING_ENABLED] ?: true }
    val vibrationEnabled: Flow<Boolean> = dataStore.data.map { it[VIBRATION_ENABLED] ?: true }
    val suggestionDelayMs: Flow<Int> = dataStore.data.map { it[SUGGESTION_DELAY_MS]?.toIntOrNull() ?: 1000 }
    val maxSuggestions: Flow<Int> = dataStore.data.map { it[MAX_SUGGESTIONS]?.toIntOrNull() ?: 3 }

    suspend fun setApiKey(key: String) {
        dataStore.edit { it[API_KEY] = key }
    }

    suspend fun setAiProvider(provider: String) {
        dataStore.edit { it[AI_PROVIDER] = provider }
    }

    suspend fun setAutoSuggestEnabled(enabled: Boolean) {
        dataStore.edit { it[AUTO_SUGGEST_ENABLED] = enabled }
    }

    suspend fun setContextReadingEnabled(enabled: Boolean) {
        dataStore.edit { it[CONTEXT_READING_ENABLED] = enabled }
    }

    suspend fun setLearningEnabled(enabled: Boolean) {
        dataStore.edit { it[LEARNING_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { it[VIBRATION_ENABLED] = enabled }
    }

    suspend fun setSuggestionDelay(delayMs: Int) {
        dataStore.edit { it[SUGGESTION_DELAY_MS] = delayMs.toString() }
    }

    suspend fun setMaxSuggestions(max: Int) {
        dataStore.edit { it[MAX_SUGGESTIONS] = max.toString() }
    }
}
