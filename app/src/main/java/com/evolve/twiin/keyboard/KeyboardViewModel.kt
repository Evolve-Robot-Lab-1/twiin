package com.evolve.twiin.keyboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evolve.twiin.ai.AIService
import com.evolve.twiin.data.model.Message
import com.evolve.twiin.data.preferences.SettingsManager
import com.evolve.twiin.data.repository.TwiinRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KeyboardViewModel @Inject constructor(
    private val aiService: AIService,
    private val repository: TwiinRepository,
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(KeyboardUiState())
    val uiState: StateFlow<KeyboardUiState> = _uiState.asStateFlow()

    private var currentPackageName = ""
    private var suggestionJob: Job? = null

    fun onInputStarted(packageName: String, inputType: Int) {
        currentPackageName = packageName
        _uiState.value = _uiState.value.copy(
            currentText = "",
            suggestions = emptyList(),
            isLoading = false
        )
    }

    fun onTextChanged(text: String) {
        _uiState.value = _uiState.value.copy(currentText = text)

        // Cancel previous suggestion job
        suggestionJob?.cancel()

        // Start new suggestion job with debounce
        suggestionJob = viewModelScope.launch {
            val autoSuggestEnabled = settingsManager.autoSuggestEnabled.first()
            if (!autoSuggestEnabled) return@launch

            val delayMs = settingsManager.suggestionDelayMs.first()
            delay(delayMs.toLong())

            generateSuggestions(text)
        }
    }

    private suspend fun generateSuggestions(text: String) {
        _uiState.value = _uiState.value.copy(isLoading = true)

        try {
            // Get conversation history
            val conversationHistory = repository.getMessagesByApp(currentPackageName, 20)
                .first()

            // Get user profile
            val userProfile = repository.getUserProfileOnce()

            // Get max suggestions from settings
            val maxSuggestions = settingsManager.maxSuggestions.first()

            // Generate AI suggestions
            val suggestions = aiService.generateSuggestions(
                currentText = text,
                conversationHistory = conversationHistory,
                userProfile = userProfile,
                maxSuggestions = maxSuggestions
            )

            _uiState.value = _uiState.value.copy(
                suggestions = suggestions,
                isLoading = false
            )
        } catch (e: Exception) {
            e.printStackTrace()
            _uiState.value = _uiState.value.copy(
                suggestions = emptyList(),
                isLoading = false
            )
        }
    }

    fun onSuggestionAccepted(suggestion: String) {
        viewModelScope.launch {
            // Save accepted suggestion
            repository.saveMessage(
                Message(
                    text = suggestion,
                    isUserMessage = false,
                    appPackage = currentPackageName,
                    wasAccepted = true
                )
            )

            // Learn from acceptance
            val learningEnabled = settingsManager.learningEnabled.first()
            if (learningEnabled) {
                updateUserProfile(suggestion)
            }
        }
    }

    fun onMessageSent(message: String) {
        viewModelScope.launch {
            // Save user message
            repository.saveMessage(
                Message(
                    text = message,
                    isUserMessage = true,
                    appPackage = currentPackageName
                )
            )

            // Learn from user's message
            val learningEnabled = settingsManager.learningEnabled.first()
            if (learningEnabled) {
                updateUserProfile(message)
            }

            // Clear suggestions
            _uiState.value = _uiState.value.copy(
                currentText = "",
                suggestions = emptyList()
            )
        }
    }

    private suspend fun updateUserProfile(text: String) {
        // Simple learning: extract common phrases and patterns
        // In a production app, this would be more sophisticated
        val profile = repository.getUserProfileOnce() ?: return

        // Extract words/phrases and update profile
        // This is a placeholder - real implementation would use NLP
        repository.saveUserProfile(profile)
    }

    fun generateSmartReply() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val conversationHistory = repository.getMessagesByApp(currentPackageName, 10)
                    .first()
                val userProfile = repository.getUserProfileOnce()

                val reply = aiService.generateReply(conversationHistory, userProfile)

                _uiState.value = _uiState.value.copy(
                    currentText = reply,
                    isLoading = false
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}

data class KeyboardUiState(
    val currentText: String = "",
    val suggestions: List<String> = emptyList(),
    val isLoading: Boolean = false
)
