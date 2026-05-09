package com.example.aurasync.data.local

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.aurasync.data.local.dao.JournalDao
import com.example.aurasync.data.local.dao.Phq9Dao
import com.example.aurasync.data.local.dao.Pmq9Dao
import com.example.aurasync.data.local.dao.SleepDao
import com.example.aurasync.data.local.dao.UserDao
import com.example.aurasync.data.local.dao.MedicineDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.serialization.json.*

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val phq9Dao: Phq9Dao,
    private val pmq9Dao: Pmq9Dao,
    private val userDao: UserDao,
    private val journalDao: JournalDao,
    private val sleepDao: SleepDao,
    private val medicineDao: MedicineDao,
    private val supabaseClient: SupabaseClient
) : CoroutineWorker(appContext, workerParams) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US)

    override suspend fun doWork(): Result = coroutineScope {
        try {
            val unsyncedPhq9 = phq9Dao.getUnsyncedPhq9Submissions()
            val unsyncedPmq9 = pmq9Dao.getUnsyncedPmq9Submissions()
            val unsyncedJournals = journalDao.getUnsyncedJournals()
            val unsyncedSleep = sleepDao.getUnsyncedSleepRecords()
            val unsyncedMedicines = medicineDao.getUnsyncedMedicines()

            val currentUserId = supabaseClient.auth.currentUserOrNull()?.id
            if (currentUserId != null) {
                // --- PUSH DATA TO CLOUD FIRST ---
                if (!(unsyncedPhq9.isEmpty() && unsyncedPmq9.isEmpty() && unsyncedJournals.isEmpty() && unsyncedSleep.isEmpty() && unsyncedMedicines.isEmpty())) {
                    val phq9Syncs = unsyncedPhq9.map { entity ->
                        async {
                            val domain = entity.toDomain()
                            val data = mapOf(
                                "user_id" to domain.userId,
                                "submitted_at" to dateFormat.format(domain.submittedAt),
                                "q1_score" to domain.scores.getOrElse(0) { 0 },
                                "q2_score" to domain.scores.getOrElse(1) { 0 },
                                "q3_score" to domain.scores.getOrElse(2) { 0 },
                                "q4_score" to domain.scores.getOrElse(3) { 0 },
                                "q5_score" to domain.scores.getOrElse(4) { 0 },
                                "q6_score" to domain.scores.getOrElse(5) { 0 },
                                "q7_score" to domain.scores.getOrElse(6) { 0 },
                                "q8_score" to domain.scores.getOrElse(7) { 0 },
                                "q9_score" to domain.scores.getOrElse(8) { 0 },
                                "severity_level" to domain.severityLevel.name.lowercase()
                            )
                            supabaseClient.postgrest.from("phq9_submissions").insert(data)
                            phq9Dao.markAsSynced(entity.id)
                        }
                    }

                    val pmq9Syncs = unsyncedPmq9.map { entity ->
                        async {
                            val domain = entity.toDomain()
                            val data = mapOf(
                                "user_id" to domain.userId,
                                "submitted_at" to dateFormat.format(domain.submittedAt),
                                "q1_score" to domain.scores.getOrElse(0) { 0 },
                                "q2_score" to domain.scores.getOrElse(1) { 0 },
                                "q3_score" to domain.scores.getOrElse(2) { 0 },
                                "q4_score" to domain.scores.getOrElse(3) { 0 },
                                "q5_score" to domain.scores.getOrElse(4) { 0 },
                                "q6_score" to domain.scores.getOrElse(5) { 0 },
                                "q7_score" to domain.scores.getOrElse(6) { 0 },
                                "q8_score" to domain.scores.getOrElse(7) { 0 },
                                "q9_score" to domain.scores.getOrElse(8) { 0 },
                                "severity_level" to domain.severityLevel.name.lowercase()
                            )
                            supabaseClient.postgrest.from("pmq9_submissions").insert(data)
                            pmq9Dao.markAsSynced(entity.id)
                        }
                    }

                    val journalSyncs = unsyncedJournals.map { entity ->
                        async {
                            val data = mapOf(
                                "id" to entity.id,
                                "user_id" to entity.userId,
                                "content" to entity.content,
                                "date" to dateFormat.format(entity.date),
                                "is_active" to entity.isActive
                            )
                            supabaseClient.postgrest.from("journals").upsert(data)
                            journalDao.markAsSynced(entity.id)
                        }
                    }

                    val sleepSyncs = unsyncedSleep.map { entity ->
                        async {
                            val data = mapOf(
                                "id" to entity.id,
                                "user_id" to entity.userId,
                                "duration_hours" to entity.durationHours,
                                "quality" to entity.quality,
                                "note" to entity.note,
                                "date" to dateFormat.format(entity.date)
                            )
                            supabaseClient.postgrest.from("sleep_records").upsert(data)
                            sleepDao.markAsSynced(entity.id)
                        }
                    }

                    val medicineSyncs = unsyncedMedicines.map { entity ->
                        async {
                            if (!entity.isActive) {
                                supabaseClient.postgrest.from("medicines").delete { filter { eq("id", entity.id) } }
                                medicineDao.deleteMedicine(entity)
                            } else {
                                val data = buildJsonObject {
                                    put("id", entity.id)
                                    put("user_id", entity.userId.takeIf { it.isNotBlank() } ?: currentUserId ?: "")
                                    put("name", entity.name)
                                    put("frequency", entity.frequency)
                                    put("days_of_week", entity.daysOfWeek)
                                    put("time_hour", entity.timeHour)
                                    put("time_minute", entity.timeMinute)
                                }
                                supabaseClient.postgrest.from("medicines").upsert(data)
                                medicineDao.markAsSynced(entity.id)
                            }
                        }
                    }

                    (phq9Syncs + pmq9Syncs + journalSyncs + sleepSyncs + medicineSyncs).awaitAll()
                }

                // --- THEN PULL DATA FROM CLOUD ---
                try {
                    val remotePhq9 = supabaseClient.postgrest.from("phq9_submissions").select {
                        filter { eq("user_id", currentUserId) }
                    }.decodeList<JsonObject>()
                    val phq9Entities = remotePhq9.mapNotNull { json ->
                        try {
                            val id = json["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val submittedAtStr = json["submitted_at"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val date = try {
                                java.time.Instant.parse(submittedAtStr).toEpochMilli()
                            } catch (e: Exception) {
                                try { dateFormat.parse(submittedAtStr)?.time ?: System.currentTimeMillis() }
                                catch (e2: Exception) { System.currentTimeMillis() }
                            }
                            val scores = listOf(
                                json["q1_score"]?.jsonPrimitive?.int ?: 0,
                                json["q2_score"]?.jsonPrimitive?.int ?: 0,
                                json["q3_score"]?.jsonPrimitive?.int ?: 0,
                                json["q4_score"]?.jsonPrimitive?.int ?: 0,
                                json["q5_score"]?.jsonPrimitive?.int ?: 0,
                                json["q6_score"]?.jsonPrimitive?.int ?: 0,
                                json["q7_score"]?.jsonPrimitive?.int ?: 0,
                                json["q8_score"]?.jsonPrimitive?.int ?: 0,
                                json["q9_score"]?.jsonPrimitive?.int ?: 0
                            )
                            com.example.aurasync.data.local.entity.Phq9Entity(
                                id = id,
                                userId = currentUserId,
                                submittedAt = java.util.Date(date),
                                scores = scores,
                                totalScore = scores.sum(),
                                severityLevel = com.example.aurasync.data.model.SeverityLevel.fromPhq9Score(scores.sum()),
                                isSynced = true
                            )
                        } catch (e: Exception) { null }
                    }
                    phq9Entities.forEach { phq9Dao.insertPhq9Submission(it) }

                    val remotePmq9 = supabaseClient.postgrest.from("pmq9_submissions").select {
                        filter { eq("user_id", currentUserId) }
                    }.decodeList<JsonObject>()
                    val pmq9Entities = remotePmq9.mapNotNull { json ->
                        try {
                            val id = json["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val submittedAtStr = json["submitted_at"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val date = try {
                                java.time.Instant.parse(submittedAtStr).toEpochMilli()
                            } catch (e: Exception) {
                                try { dateFormat.parse(submittedAtStr)?.time ?: System.currentTimeMillis() }
                                catch (e2: Exception) { System.currentTimeMillis() }
                            }
                            val scores = listOf(
                                json["q1_score"]?.jsonPrimitive?.int ?: 0,
                                json["q2_score"]?.jsonPrimitive?.int ?: 0,
                                json["q3_score"]?.jsonPrimitive?.int ?: 0,
                                json["q4_score"]?.jsonPrimitive?.int ?: 0,
                                json["q5_score"]?.jsonPrimitive?.int ?: 0,
                                json["q6_score"]?.jsonPrimitive?.int ?: 0,
                                json["q7_score"]?.jsonPrimitive?.int ?: 0,
                                json["q8_score"]?.jsonPrimitive?.int ?: 0,
                                json["q9_score"]?.jsonPrimitive?.int ?: 0
                            )
                            com.example.aurasync.data.local.entity.Pmq9Entity(
                                id = id,
                                userId = currentUserId,
                                submittedAt = java.util.Date(date),
                                scores = scores,
                                totalScore = scores.sum(),
                                severityLevel = com.example.aurasync.data.model.SeverityLevel.fromPmq9Score(scores.sum()),
                                isSynced = true
                            )
                        } catch (e: Exception) { null }
                    }
                    pmq9Entities.forEach { pmq9Dao.insertPmq9Submission(it) }

                    val remoteJournals = supabaseClient.postgrest.from("journals").select {
                        filter { eq("user_id", currentUserId) }
                    }.decodeList<JsonObject>()
                    val journalEntities = remoteJournals.mapNotNull { json ->
                        try {
                            val id = json["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val content = json["content"]?.jsonPrimitive?.content ?: ""
                            val dateStr = json["date"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val date = try {
                                java.time.Instant.parse(dateStr).toEpochMilli()
                            } catch (e: Exception) {
                                try { dateFormat.parse(dateStr)?.time ?: System.currentTimeMillis() }
                                catch (e2: Exception) { System.currentTimeMillis() }
                            }
                            val isActive = json["is_active"]?.jsonPrimitive?.booleanOrNull ?: true
                            com.example.aurasync.data.local.entity.JournalEntity(
                                id = id,
                                userId = currentUserId,
                                content = content,
                                date = java.util.Date(date),
                                isSynced = true,
                                isActive = isActive
                            )
                        } catch (e: Exception) { null }
                    }
                    journalEntities.forEach { journalDao.insertJournal(it) }

                    val remoteSleep = supabaseClient.postgrest.from("sleep_records").select {
                        filter { eq("user_id", currentUserId) }
                    }.decodeList<JsonObject>()
                    val sleepEntities = remoteSleep.mapNotNull { json ->
                        try {
                            val id = json["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val duration = json["duration_hours"]?.jsonPrimitive?.float ?: 0f
                            val quality = json["quality"]?.jsonPrimitive?.int ?: 0
                            val note = json["note"]?.jsonPrimitive?.content
                            val dateStr = json["date"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val date = try {
                                java.time.Instant.parse(dateStr).toEpochMilli()
                            } catch (e: Exception) {
                                try { dateFormat.parse(dateStr)?.time ?: System.currentTimeMillis() }
                                catch (e2: Exception) { System.currentTimeMillis() }
                            }
                            com.example.aurasync.data.local.entity.SleepEntity(
                                id = id,
                                userId = currentUserId,
                                durationHours = duration,
                                quality = quality,
                                note = note,
                                date = java.util.Date(date),
                                isSynced = true
                            )
                        } catch (e: Exception) { null }
                    }
                    sleepEntities.forEach { sleepDao.insertSleepRecord(it) }
                    
                    val remoteMedicines = supabaseClient.postgrest.from("medicines").select {
                        filter { eq("user_id", currentUserId) }
                    }.decodeList<JsonObject>()
                    val medicineEntities = remoteMedicines.mapNotNull { json ->
                        try {
                            val id = json["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                            val name = json["name"]?.jsonPrimitive?.content ?: ""
                            val frequency = json["frequency"]?.jsonPrimitive?.content ?: "EVERYDAY"
                            val daysOfWeek = json["days_of_week"]?.jsonPrimitive?.content ?: ""
                            val timeHour = json["time_hour"]?.jsonPrimitive?.int ?: 8
                            val timeMinute = json["time_minute"]?.jsonPrimitive?.int ?: 0
                            com.example.aurasync.data.local.entity.MedicineEntity(
                                id = id,
                                userId = currentUserId,
                                name = name,
                                frequency = frequency,
                                daysOfWeek = daysOfWeek,
                                timeHour = timeHour,
                                timeMinute = timeMinute,
                                isActive = true,
                                isSynced = true
                            )
                        } catch (e: Exception) { null }
                    }
                    medicineEntities.forEach { medicineDao.insertMedicine(it) }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                // --- PULL PROFILE (if missing locally) ---
                val localUser = userDao.getUserByIdSync(currentUserId)
                if (localUser == null) {
                    try {
                        val remoteProfile = supabaseClient.postgrest.from("profiles").select {
                            filter { eq("id", currentUserId) }
                        }.decodeSingleOrNull<JsonObject>()
                        
                        if (remoteProfile != null) {
                            val email = supabaseClient.auth.currentUserOrNull()?.email ?: ""
                            val newUser = com.example.aurasync.data.local.entity.UserEntity(
                                id = currentUserId,
                                email = email,
                                fullName = remoteProfile["full_name"]?.jsonPrimitive?.content ?: "",
                                dateOfBirth = remoteProfile["date_of_birth"]?.jsonPrimitive?.content,
                                role = remoteProfile["role"]?.jsonPrimitive?.content ?: "patient",
                                emergencyContactName = remoteProfile["emergency_contact_name"]?.jsonPrimitive?.content,
                                emergencyContactPhone = remoteProfile["emergency_contact_phone"]?.jsonPrimitive?.content,
                                reminderTime = remoteProfile["reminder_time"]?.jsonPrimitive?.content ?: "08:00:00",
                                doNotDisturbStart = remoteProfile["do_not_disturb_start"]?.jsonPrimitive?.content ?: "22:00:00",
                                doNotDisturbEnd = remoteProfile["do_not_disturb_end"]?.jsonPrimitive?.content ?: "07:00:00",
                                researchConsent = remoteProfile["research_consent"]?.jsonPrimitive?.booleanOrNull ?: false,
                                isQuietHoursEnabled = remoteProfile["is_quiet_hours_enabled"]?.jsonPrimitive?.booleanOrNull ?: true,
                                reminderEnabled = remoteProfile["reminder_enabled"]?.jsonPrimitive?.booleanOrNull ?: true,
                                assessmentReminderEnabled = remoteProfile["assessment_reminder_enabled"]?.jsonPrimitive?.booleanOrNull ?: true,
                                assessmentFrequency = remoteProfile["assessment_frequency"]?.jsonPrimitive?.content ?: "Setiap Hari",
                                assessmentDays = remoteProfile["assessment_days"]?.jsonPrimitive?.content ?: "",
                                assessmentHour = remoteProfile["assessment_hour"]?.jsonPrimitive?.int ?: 8,
                                assessmentMinute = remoteProfile["assessment_minute"]?.jsonPrimitive?.int ?: 0,
                                sleepReminderEnabled = remoteProfile["sleep_reminder_enabled"]?.jsonPrimitive?.booleanOrNull ?: true,
                                sleepFrequency = remoteProfile["sleep_frequency"]?.jsonPrimitive?.content ?: "Setiap Hari",
                                sleepDays = remoteProfile["sleep_days"]?.jsonPrimitive?.content ?: "",
                                sleepHour = remoteProfile["sleep_hour"]?.jsonPrimitive?.int ?: 20,
                                sleepMinute = remoteProfile["sleep_minute"]?.jsonPrimitive?.int ?: 0,
                                journalReminderEnabled = remoteProfile["journal_reminder_enabled"]?.jsonPrimitive?.booleanOrNull ?: true,
                                journalFrequency = remoteProfile["journal_frequency"]?.jsonPrimitive?.content ?: "Setiap Hari",
                                journalDays = remoteProfile["journal_days"]?.jsonPrimitive?.content ?: "",
                                journalHour = remoteProfile["journal_hour"]?.jsonPrimitive?.int ?: 21,
                                journalMinute = remoteProfile["journal_minute"]?.jsonPrimitive?.int ?: 0,
                                riskAlertEnabled = remoteProfile["risk_alert_enabled"]?.jsonPrimitive?.booleanOrNull ?: true,

                                onboardingCompleted = remoteProfile["onboarding_completed"]?.jsonPrimitive?.booleanOrNull ?: true,
                                isActive = true,
                                lastSyncAt = System.currentTimeMillis()
                            )
                            userDao.insertUser(newUser)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // --- PUSH PROFILE ---
                userDao.getUserByIdSync(currentUserId)?.let { userEntity ->
                    val needsSync = userEntity.lastSyncAt == null || 
                        userEntity.lastSyncAt < System.currentTimeMillis() - 1000
                    
                    if (needsSync && userEntity.fullName.isNotBlank()) {
                        val userData = buildJsonObject {
                            put("full_name", userEntity.fullName)
                            put("date_of_birth", userEntity.dateOfBirth)
                            put("emergency_contact_name", userEntity.emergencyContactName)
                            put("emergency_contact_phone", userEntity.emergencyContactPhone)
                            put("reminder_time", userEntity.reminderTime)
                            put("do_not_disturb_start", userEntity.doNotDisturbStart)
                            put("do_not_disturb_end", userEntity.doNotDisturbEnd)
                            put("research_consent", userEntity.researchConsent)
                            put("is_quiet_hours_enabled", userEntity.isQuietHoursEnabled)
                            put("reminder_enabled", userEntity.reminderEnabled)
                            put("assessment_reminder_enabled", userEntity.assessmentReminderEnabled)
                            put("assessment_frequency", userEntity.assessmentFrequency)
                            put("assessment_days", userEntity.assessmentDays)
                            put("assessment_hour", userEntity.assessmentHour)
                            put("assessment_minute", userEntity.assessmentMinute)
                            put("sleep_reminder_enabled", userEntity.sleepReminderEnabled)
                            put("sleep_frequency", userEntity.sleepFrequency)
                            put("sleep_days", userEntity.sleepDays)
                            put("sleep_hour", userEntity.sleepHour)
                            put("sleep_minute", userEntity.sleepMinute)
                            put("journal_reminder_enabled", userEntity.journalReminderEnabled)
                            put("journal_frequency", userEntity.journalFrequency)
                            put("journal_days", userEntity.journalDays)
                            put("journal_hour", userEntity.journalHour)
                            put("journal_minute", userEntity.journalMinute)
                            put("risk_alert_enabled", userEntity.riskAlertEnabled)

                            put("onboarding_completed", userEntity.onboardingCompleted)
                            put("is_active", userEntity.isActive)
                            put("updated_at", dateFormat.format(java.util.Date()))
                        }
                        supabaseClient.postgrest.from("profiles").update(userData) {
                            filter { eq("id", currentUserId) }
                        }
                        // Mark as synced
                        userDao.insertUser(userEntity.copy(lastSyncAt = System.currentTimeMillis()))
                    }
                }
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        fun startSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "data_sync",
                ExistingWorkPolicy.REPLACE,
                syncRequest
            )
        }
    }
}
