package com.example.aurasync.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.aurasync.data.local.dao.*
import com.example.aurasync.data.local.entity.*

@Database(
    entities = [
        Phq9Entity::class, 
        Pmq9Entity::class, 
        UserEntity::class, 
        StreakEntity::class, 
        JournalEntity::class, 
        SleepEntity::class, 
        MedicineEntity::class,
        SystemReminderEntity::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun phq9Dao(): Phq9Dao
    abstract fun pmq9Dao(): Pmq9Dao
    abstract fun userDao(): UserDao
    abstract fun streakDao(): StreakDao
    abstract fun journalDao(): JournalDao
    abstract fun sleepDao(): SleepDao
    abstract fun medicineDao(): MedicineDao
    abstract fun systemReminderDao(): SystemReminderDao
}
