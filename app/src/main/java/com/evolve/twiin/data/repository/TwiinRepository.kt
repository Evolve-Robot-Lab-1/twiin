package com.evolve.twiin.data.repository

import com.evolve.twiin.data.local.TwiinDao
import com.evolve.twiin.data.model.ConversationContext
import com.evolve.twiin.data.model.Message
import com.evolve.twiin.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TwiinRepository @Inject constructor(
    private val dao: TwiinDao
) {
    // Messages
    suspend fun saveMessage(message: Message) = dao.insertMessage(message)

    fun getRecentMessages(limit: Int = 100): Flow<List<Message>> =
        dao.getRecentMessages(limit)

    fun getMessagesByApp(appPackage: String, limit: Int = 50): Flow<List<Message>> =
        dao.getMessagesByApp(appPackage, limit)

    fun getConversationMessages(conversationId: String): Flow<List<Message>> =
        dao.getConversationMessages(conversationId)

    suspend fun getUserMessages(limit: Int = 500): List<Message> =
        dao.getUserMessages(limit)

    // Conversation Context
    suspend fun saveConversationContext(context: ConversationContext) =
        dao.insertConversationContext(context)

    suspend fun getConversationContext(conversationId: String): ConversationContext? =
        dao.getConversationContext(conversationId)

    fun getRecentConversations(limit: Int = 20): Flow<List<ConversationContext>> =
        dao.getRecentConversations(limit)

    // User Profile
    suspend fun saveUserProfile(profile: UserProfile) =
        dao.insertUserProfile(profile)

    fun getUserProfile(): Flow<UserProfile?> =
        dao.getUserProfile()

    suspend fun getUserProfileOnce(): UserProfile? =
        dao.getUserProfileOnce()

    // Analytics
    suspend fun getSuggestionAcceptanceRate(): Float {
        val accepted = dao.getAcceptedSuggestionsCount()
        val total = dao.getTotalSuggestionsCount()
        return if (total > 0) accepted.toFloat() / total else 0f
    }

    // Cleanup
    suspend fun cleanupOldData(daysToKeep: Int = 30) {
        val cutoffTimestamp = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
        dao.deleteOldMessages(cutoffTimestamp)
    }
}
