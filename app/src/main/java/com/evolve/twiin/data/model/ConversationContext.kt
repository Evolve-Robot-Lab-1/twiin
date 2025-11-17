package com.evolve.twiin.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversation_context")
data class ConversationContext(
    @PrimaryKey
    val conversationId: String,
    val appPackage: String,
    val contactName: String? = null,
    val lastMessage: String? = null,
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val messageHistory: String = "[]"  // JSON array of recent messages
)
