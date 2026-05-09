package com.example.aurasync.data.local.dao

import androidx.room.*
import com.example.aurasync.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserByIdSync(userId: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT preferredLanguage FROM users WHERE id = :userId")
    fun getLanguage(userId: String): Flow<String?>

    @Query("SELECT themePreference FROM users WHERE id = :userId")
    fun getTheme(userId: String): Flow<String?>

    @Query("SELECT fontSizePreference FROM users WHERE id = :userId")
    fun getFontSize(userId: String): Flow<String?>
}
