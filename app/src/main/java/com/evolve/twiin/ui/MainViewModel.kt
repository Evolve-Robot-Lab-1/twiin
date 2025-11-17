package com.evolve.twiin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evolve.twiin.data.model.UserProfile
import com.evolve.twiin.data.preferences.SettingsManager
import com.evolve.twiin.data.repository.TwiinRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: TwiinRepository,
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
        loadProfile()
        loadStatistics()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                settingsManager.apiKey,
                settingsManager.autoSuggestEnabled,
                settingsManager.contextReadingEnabled,
                settingsManager.learningEnabled,
                settingsManager.vibrationEnabled
            ) { apiKey, autoSuggest, contextReading, learning, vibration ->
                _uiState.value.copy(
                    apiKey = apiKey,
                    autoSuggestEnabled = autoSuggest,
                    contextReadingEnabled = contextReading,
                    learningEnabled = learning,
                    vibrationEnabled = vibration
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            repository.getUserProfile().collect { profile ->
                if (profile != null) {
                    _uiState.value = _uiState.value.copy(
                        userName = profile.name,
                        personality = profile.personality
                    )
                }
            }
        }
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            repository.getRecentMessages().collect { messages ->
                val acceptanceRate = repository.getSuggestionAcceptanceRate()
                _uiState.value = _uiState.value.copy(
                    totalMessages = messages.size,
                    acceptanceRate = acceptanceRate
                )
            }
        }
    }

    fun updateApiKey(key: String) {
        _uiState.value = _uiState.value.copy(apiKey = key)
        viewModelScope.launch {
            settingsManager.setApiKey(key)
        }
    }

    fun toggleAutoSuggest() {
        viewModelScope.launch {
            settingsManager.setAutoSuggestEnabled(!_uiState.value.autoSuggestEnabled)
        }
    }

    fun toggleContextReading() {
        viewModelScope.launch {
            settingsManager.setContextReadingEnabled(!_uiState.value.contextReadingEnabled)
        }
    }

    fun toggleLearning() {
        viewModelScope.launch {
            settingsManager.setLearningEnabled(!_uiState.value.learningEnabled)
        }
    }

    fun toggleVibration() {
        viewModelScope.launch {
            settingsManager.setVibrationEnabled(!_uiState.value.vibrationEnabled)
        }
    }

    fun updateUserName(name: String) {
        _uiState.value = _uiState.value.copy(userName = name)
    }

    fun updatePersonality(personality: String) {
        _uiState.value = _uiState.value.copy(personality = personality)
    }

    fun saveProfile() {
        viewModelScope.launch {
            val currentProfile = repository.getUserProfileOnce() ?: UserProfile()
            val updatedProfile = currentProfile.copy(
                name = _uiState.value.userName,
                personality = _uiState.value.personality
            )
            repository.saveUserProfile(updatedProfile)
        }
    }

    fun exportData() {
        viewModelScope.launch {
            // Export data to JSON file
            // This would trigger a file picker to save the data
            // Implementation depends on Android's file APIs
        }
    }
}

data class MainUiState(
    val apiKey: String = "",
    val autoSuggestEnabled: Boolean = true,
    val contextReadingEnabled: Boolean = false,
    val learningEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val userName: String = "",
    val personality: String = "",
    val totalMessages: Int = 0,
    val acceptanceRate: Float = 0f
)
