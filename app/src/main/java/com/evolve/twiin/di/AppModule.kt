package com.evolve.twiin.di

import android.content.Context
import androidx.room.Room
import com.evolve.twiin.ai.AIService
import com.evolve.twiin.ai.OpenAIService
import com.evolve.twiin.data.local.TwiinDao
import com.evolve.twiin.data.local.TwiinDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTwiinDatabase(@ApplicationContext context: Context): TwiinDatabase {
        return Room.databaseBuilder(
            context,
            TwiinDatabase::class.java,
            "twiin_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideTwiinDao(database: TwiinDatabase): TwiinDao {
        return database.twiinDao()
    }

    @Provides
    @Singleton
    fun provideAIService(): AIService {
        return OpenAIService()
    }
}
