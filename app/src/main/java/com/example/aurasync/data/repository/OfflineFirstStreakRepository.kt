package com.example.aurasync.data.repository

import com.example.aurasync.data.local.dao.StreakDao
import com.example.aurasync.data.local.entity.StreakEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@Singleton
class OfflineFirstStreakRepository @Inject constructor(
    private val streakDao: StreakDao,
    private val authRepository: AuthRepository
) : StreakRepository {

    private fun getUserIdFlow(): Flow<String?> = flowOf(authRepository.getCurrentUser()?.id)

    override fun getStreakCount(): Flow<Int> {
        return getUserIdFlow().flatMapLatest { userId ->
            if (userId == null) flowOf(0)
            else streakDao.getStreakByUserId(userId).map { it?.streakCount ?: 0 }
        }
    }

    override suspend fun incrementStreak() {
        val userId = authRepository.getCurrentUser()?.id ?: return
        val currentStreak = streakDao.getStreakByUserId(userId).firstOrNull()
        if (currentStreak == null) {
            streakDao.insertStreak(StreakEntity(userId, 1, Date()))
        } else {
            streakDao.incrementStreak(userId, Date())
        }
    }

    override suspend fun resetStreak() {
        val userId = authRepository.getCurrentUser()?.id ?: return
        streakDao.resetStreak(userId)
    }

    override suspend fun updateLastAssessmentDate() {
        // Handled in incrementStreak
    }
}
