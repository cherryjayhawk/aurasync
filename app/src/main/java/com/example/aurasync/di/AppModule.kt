package com.example.aurasync.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.aurasync.data.local.AppDatabase
import com.example.aurasync.data.local.dao.JournalDao
import com.example.aurasync.data.local.dao.Phq9Dao
import com.example.aurasync.data.local.dao.Pmq9Dao
import com.example.aurasync.data.local.dao.SleepDao
import com.example.aurasync.data.local.dao.StreakDao
import com.example.aurasync.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Add future migrations here instead of destroying user data
    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Schema change v3 → v4 was handled by destructive migration previously.
            // For existing installs still on v3, create any missing tables/columns.
            // Current v4 installs: no-op.
        }
    }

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
        )
        .addMigrations(MIGRATION_3_4)
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun providePhq9Dao(database: AppDatabase): Phq9Dao = database.phq9Dao()

    @Provides
    fun providePmq9Dao(database: AppDatabase): Pmq9Dao = database.pmq9Dao()

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()

    @Provides
    fun provideStreakDao(database: AppDatabase): StreakDao = database.streakDao()

    @Provides
    fun provideJournalDao(database: AppDatabase): JournalDao = database.journalDao()

    @Provides
    fun provideSleepDao(database: AppDatabase): SleepDao = database.sleepDao()

    @Provides
    fun provideMedicineDao(database: AppDatabase) = database.medicineDao()

    @Provides
    fun provideSystemReminderDao(database: AppDatabase) = database.systemReminderDao()
}
