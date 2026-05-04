package com.example.aurasync.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.aurasync.data.local.dao.Phq9Dao
import com.example.aurasync.data.local.dao.Pmq9Dao
import com.example.aurasync.data.local.entity.Phq9Entity
import com.example.aurasync.data.local.entity.Pmq9Entity

@Database(entities = [Phq9Entity::class, Pmq9Entity::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun phq9Dao(): Phq9Dao
    abstract fun pmq9Dao(): Pmq9Dao
}
