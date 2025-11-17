package com.evolve.twiin.ai

import com.evolve.twiin.data.model.Message
import com.evolve.twiin.data.model.UserProfile
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenAIService @Inject constructor() : AIService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val JSON = "application/json; charset=utf-8".toMediaType()

    data class ChatMessage(
        val role: String,
        val content: String
    )

    data class ChatRequest(
        val model: String = "gpt-3.5-turbo",
        val messages: List<ChatMessage>,
        val temperature: Double = 0.7,
        val max_tokens: Int = 150,
        val n: Int = 1
    )

    data class ChatChoice(
        val message: ChatMessage,
        val index: Int,
        @SerializedName("finish_reason") val finishReason: String
    )

    data class ChatResponse(
        val id: String,
        val choices: List<ChatChoice>
    )

    override suspend fun generateSuggestions(
        currentText: String,
        conversationHistory: List<Message>,
        userProfile: UserProfile?,
        maxSuggestions: Int
    ): List<String> = withContext(Dispatchers.IO) {
        try {
            val systemPrompt = buildSystemPrompt(userProfile)
            val contextPrompt = buildContextPrompt(conversationHistory, currentText)

            val messages = listOf(
                ChatMessage("system", systemPrompt),
                ChatMessage("user", contextPrompt)
            )

            val request = ChatRequest(
                messages = messages,
                n = maxSuggestions,
                max_tokens = 100
            )

            val response = makeAPICall(request)
            response?.choices?.map { it.message.content.trim() } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun generateReply(
        conversationHistory: List<Message>,
        userProfile: UserProfile?
    ): String = withContext(Dispatchers.IO) {
        try {
            val systemPrompt = buildSystemPrompt(userProfile)
            val conversationPrompt = buildConversationPrompt(conversationHistory)

            val messages = listOf(
                ChatMessage("system", systemPrompt),
                ChatMessage("user", conversationPrompt)
            )

            val request = ChatRequest(messages = messages, max_tokens = 200)
            val response = makeAPICall(request)
            response?.choices?.firstOrNull()?.message?.content?.trim() ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    override suspend fun improveText(
        text: String,
        userProfile: UserProfile?
    ): String = withContext(Dispatchers.IO) {
        try {
            val systemPrompt = buildSystemPrompt(userProfile)
            val messages = listOf(
                ChatMessage("system", systemPrompt),
                ChatMessage("user", "Improve this text while maintaining my style: \"$text\"")
            )

            val request = ChatRequest(messages = messages, max_tokens = 150)
            val response = makeAPICall(request)
            response?.choices?.firstOrNull()?.message?.content?.trim() ?: text
        } catch (e: Exception) {
            e.printStackTrace()
            text
        }
    }

    private fun buildSystemPrompt(userProfile: UserProfile?): String {
        val basePrompt = "You are a digital twin AI assistant helping the user write messages."

        if (userProfile == null) {
            return "$basePrompt Be helpful, concise, and natural."
        }

        return buildString {
            append(basePrompt)
            if (userProfile.personality.isNotEmpty()) {
                append(" User personality: ${userProfile.personality}.")
            }
            if (userProfile.communicationStyle.isNotEmpty()) {
                append(" Communication style: ${userProfile.communicationStyle}.")
            }
            append(" Write as if you are the user, matching their tone and style exactly.")
        }
    }

    private fun buildContextPrompt(conversationHistory: List<Message>, currentText: String): String {
        val context = conversationHistory.takeLast(5).joinToString("\n") {
            "${if (it.isUserMessage) "User" else "Other"}: ${it.text}"
        }

        return buildString {
            if (context.isNotEmpty()) {
                append("Conversation context:\n$context\n\n")
            }
            append("Current input: \"$currentText\"\n\n")
            append("Suggest ${if (currentText.isEmpty()) "opening messages" else "completions"} that match the user's style.")
        }
    }

    private fun buildConversationPrompt(conversationHistory: List<Message>): String {
        val context = conversationHistory.takeLast(10).joinToString("\n") {
            "${if (it.isUserMessage) "You" else "Other"}: ${it.text}"
        }
        return "Based on this conversation, generate an appropriate reply:\n\n$context"
    }

    private suspend fun makeAPICall(request: ChatRequest): ChatResponse? {
        // Note: API key should be set by user in settings
        val apiKey = getApiKey() ?: return null

        val json = gson.toJson(request)
        val body = json.toRequestBody(JSON)

        val httpRequest = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(body)
            .build()

        return try {
            val response = client.newCall(httpRequest).execute()
            if (response.isSuccessful) {
                response.body?.string()?.let { gson.fromJson(it, ChatResponse::class.java) }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun getApiKey(): String? {
        // This will be retrieved from SettingsManager in actual implementation
        // For now, return null - user must configure
        return null
    }
}
