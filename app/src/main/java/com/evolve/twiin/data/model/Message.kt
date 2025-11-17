package com.evolve.twiin.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isUserMessage: Boolean,  // true if user typed, false if AI suggested
    val appPackage: String? = null,  // e.g., "com.whatsapp"
    val conversationId: String? = null,
    val wasAccepted: Boolean = false  // true if user accepted AI suggestion
)
