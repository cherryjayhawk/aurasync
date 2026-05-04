package com.example.aurasync.di

import android.content.Context
import androidx.room.Room
import com.example.aurasync.data.local.AppDatabase
import com.example.aurasync.data.local.dao.Phq9Dao
import com.example.aurasync.data.local.dao.Pmq9Dao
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
    fun provideContext(@ApplicationContext context: Context): Context {
        return context
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "aurasync_db"
        ).build()
    }

    @Provides
    fun providePhq9Dao(database: AppDatabase): Phq9Dao = database.phq9Dao()

    @Provides
    fun providePmq9Dao(database: AppDatabase): Pmq9Dao = database.pmq9Dao()
}
