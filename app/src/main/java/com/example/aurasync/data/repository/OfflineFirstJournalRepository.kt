package com.example.aurasync.data.repository

import com.example.aurasync.data.local.dao.JournalDao
import com.example.aurasync.data.local.entity.JournalEntity
import com.example.aurasync.data.model.Journal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstJournalRepository @Inject constructor(
    private val journalDao: JournalDao,
    private val authRepository: AuthRepository,
    private val context: android.content.Context
) : JournalRepository {

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun getJournals(): Flow<List<Journal>> {
        val userId = authRepository.getCurrentUser()?.id
        return if (userId == null) flowOf(emptyList())
        else journalDao.getJournalsByUserId(userId).map { entities ->
            entities.map { Journal(it.id, it.userId, it.content, it.date, it.isSynced) }
        }
    }

    override suspend fun saveJournal(content: String): Result<Unit> {
        return try {
            val userId = authRepository.getCurrentUser()?.id ?: return Result.failure(Exception("Not logged in"))
            val journal = JournalEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                content = content,
                date = Date(),
                isSynced = false
            )
            journalDao.insertJournal(journal)
            com.example.aurasync.data.local.SyncWorker.startSync(context)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
