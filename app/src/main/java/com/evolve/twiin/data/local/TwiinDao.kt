package com.evolve.twiin.data.local

import androidx.room.*
import com.evolve.twiin.data.model.ConversationContext
import com.evolve.twiin.data.model.Message
import com.evolve.twiin.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface TwiinDao {
    // Messages
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message): Long

    @Query("SELECT * FROM messages ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentMessages(limit: Int = 100): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE appPackage = :appPackage ORDER BY timestamp DESC LIMIT :limit")
    fun getMessagesByApp(appPackage: String, limit: Int = 50): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getConversationMessages(conversationId: String): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE isUserMessage = 1 ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getUserMessages(limit: Int = 500): List<Message>

    // Conversation Context
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversationContext(context: ConversationContext)

    @Query("SELECT * FROM conversation_context WHERE conversationId = :conversationId")
    suspend fun getConversationContext(conversationId: String): ConversationContext?

    @Query("SELECT * FROM conversation_context ORDER BY lastMessageTimestamp DESC LIMIT :limit")
    fun getRecentConversations(limit: Int = 20): Flow<List<ConversationContext>>

    // User Profile
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfileOnce(): UserProfile?

    // Analytics
    @Query("SELECT COUNT(*) FROM messages WHERE isUserMessage = 0 AND wasAccepted = 1")
    suspend fun getAcceptedSuggestionsCount(): Int

    @Query("SELECT COUNT(*) FROM messages WHERE isUserMessage = 0")
    suspend fun getTotalSuggestionsCount(): Int

    // Cleanup
    @Query("DELETE FROM messages WHERE timestamp < :timestamp")
    suspend fun deleteOldMessages(timestamp: Long)
}
