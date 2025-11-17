package com.tracking.stepforward.di

import com.tracking.stepforward.data.repository.ActivityRepositoryImpl
import com.tracking.stepforward.data.repository.AchievementRepositoryImpl
import com.tracking.stepforward.data.repository.UserProfileRepositoryImpl
import com.tracking.stepforward.domain.repository.ActivityRepository
import com.tracking.stepforward.domain.repository.AchievementRepository
import com.tracking.stepforward.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt-Modul für Repository-Dependencies.
 * Bindet Repository-Interfaces an ihre Implementierungen.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /**
     * Bindet ActivityRepository an ActivityRepositoryImpl.
     */
    @Binds
    @Singleton
    abstract fun bindActivityRepository(
        activityRepositoryImpl: ActivityRepositoryImpl
    ): ActivityRepository

    /**
     * Bindet AchievementRepository an AchievementRepositoryImpl.
     */
    @Binds
    @Singleton
    abstract fun bindAchievementRepository(
        achievementRepositoryImpl: AchievementRepositoryImpl
    ): AchievementRepository

    /**
     * Bindet UserProfileRepository an UserProfileRepositoryImpl.
     */
    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(
        userProfileRepositoryImpl: UserProfileRepositoryImpl
    ): UserProfileRepository
}
