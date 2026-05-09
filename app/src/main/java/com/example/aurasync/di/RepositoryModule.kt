package com.example.aurasync.di

import com.example.aurasync.data.repository.MockClinicianRepository
import com.example.aurasync.data.repository.MockNotificationRepository
import com.example.aurasync.data.repository.MockSettingsRepository
import com.example.aurasync.data.repository.MockStreakRepository
import com.example.aurasync.data.repository.OfflineFirstJournalRepository
import com.example.aurasync.data.repository.OfflineFirstPhq9Repository
import com.example.aurasync.data.repository.OfflineFirstPmq9Repository
import com.example.aurasync.data.repository.OfflineFirstSettingsRepository
import com.example.aurasync.data.repository.OfflineFirstSleepRepository
import com.example.aurasync.data.repository.OfflineFirstStreakRepository
import com.example.aurasync.data.repository.Phq9Repository
import com.example.aurasync.data.repository.Pmq9Repository
import com.example.aurasync.data.repository.SettingsRepository
import com.example.aurasync.data.repository.StreakRepository
import com.example.aurasync.data.repository.NotificationRepository
import com.example.aurasync.data.repository.ClinicianRepository
import com.example.aurasync.data.repository.JournalRepository
import com.example.aurasync.data.repository.SleepRepository
import com.example.aurasync.data.repository.MedicineRepository
import com.example.aurasync.data.repository.OfflineFirstMedicineRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPhq9Repository(
        offlineFirstPhq9Repository: OfflineFirstPhq9Repository
    ): Phq9Repository

    @Binds
    @Singleton
    abstract fun bindPmq9Repository(
        offlineFirstPmq9Repository: OfflineFirstPmq9Repository
    ): Pmq9Repository

    @Binds
    @Singleton
    abstract fun bindStreakRepository(
        offlineFirstStreakRepository: OfflineFirstStreakRepository
    ): StreakRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        offlineFirstSettingsRepository: OfflineFirstSettingsRepository
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        mockNotificationRepository: MockNotificationRepository
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindClinicianRepository(
        mockClinicianRepository: MockClinicianRepository
    ): ClinicianRepository

    @Binds
    @Singleton
    abstract fun bindJournalRepository(
        offlineFirstJournalRepository: OfflineFirstJournalRepository
    ): JournalRepository

    @Binds
    @Singleton
    abstract fun bindSleepRepository(
        offlineFirstSleepRepository: OfflineFirstSleepRepository
    ): SleepRepository

    @Binds
    @Singleton
    abstract fun bindMedicineRepository(
        offlineFirstMedicineRepository: OfflineFirstMedicineRepository
    ): MedicineRepository
}
