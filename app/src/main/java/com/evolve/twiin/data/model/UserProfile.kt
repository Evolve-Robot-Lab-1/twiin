package com.evolve.twiin.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val name: String = "",
    val personality: String = "",  // Description of user's personality
    val communicationStyle: String = "",  // Formal, casual, emoji-heavy, etc.
    val commonPhrases: String = "[]",  // JSON array of frequently used phrases
    val interests: String = "[]",  // JSON array of topics
    val learningData: String = "{}"  // JSON object for ML model personalization
)
