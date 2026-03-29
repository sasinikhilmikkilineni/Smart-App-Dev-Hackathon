package com.example.hackathon.di

import android.content.Context
import androidx.room.Room
import com.example.hackathon.data.local.AppDatabase
import com.example.hackathon.data.local.IndicatorDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "voice_navigator_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideIndicatorDao(database: AppDatabase): IndicatorDao {
        return database.indicatorDao()
    }
}
