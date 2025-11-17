package com.evolve.twiin.ai

import com.evolve.twiin.data.model.Message
import com.evolve.twiin.data.model.UserProfile

interface AIService {
    suspend fun generateSuggestions(
        currentText: String,
        conversationHistory: List<Message>,
        userProfile: UserProfile?,
        maxSuggestions: Int = 3
    ): List<String>

    suspend fun generateReply(
        conversationHistory: List<Message>,
        userProfile: UserProfile?
    ): String

    suspend fun improveText(
        text: String,
        userProfile: UserProfile?
    ): String
}
