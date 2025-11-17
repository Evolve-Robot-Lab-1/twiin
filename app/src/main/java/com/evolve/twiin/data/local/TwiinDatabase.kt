package com.evolve.twiin.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.evolve.twiin.data.model.ConversationContext
import com.evolve.twiin.data.model.Message
import com.evolve.twiin.data.model.UserProfile

@Database(
    entities = [Message::class, ConversationContext::class, UserProfile::class],
    version = 1,
    exportSchema = false
)
abstract class TwiinDatabase : RoomDatabase() {
    abstract fun twiinDao(): TwiinDao
}
