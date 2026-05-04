package com.example.aurasync.di

import com.example.aurasync.data.repository.MockClinicianRepository
import com.example.aurasync.data.repository.MockNotificationRepository
import com.example.aurasync.data.repository.MockSettingsRepository
import com.example.aurasync.data.repository.MockStreakRepository
import com.example.aurasync.data.repository.OfflineFirstPhq9Repository
import com.example.aurasync.data.repository.OfflineFirstPmq9Repository
import com.example.aurasync.data.repository.Phq9Repository
import com.example.aurasync.data.repository.Pmq9Repository
import com.example.aurasync.data.repository.SettingsRepository
import com.example.aurasync.data.repository.StreakRepository
import com.example.aurasync.data.repository.NotificationRepository
import com.example.aurasync.data.repository.ClinicianRepository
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
        mockStreakRepository: MockStreakRepository
    ): StreakRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        mockSettingsRepository: MockSettingsRepository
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
}
