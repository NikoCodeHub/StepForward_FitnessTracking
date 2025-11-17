package com.tracking.stepforward.di

import android.content.Context
import androidx.room.Room
import com.tracking.stepforward.data.local.StepForwardDatabase
import com.tracking.stepforward.data.local.dao.AchievementDao
import com.tracking.stepforward.data.local.dao.DailyActivityDao
import com.tracking.stepforward.data.local.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt-Modul für Datenbank-Dependencies.
 * Stellt Room-Datenbank und DAOs bereit.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Stellt die StepForward Room-Datenbank bereit.
     *
     * @param context Application Context
     * @return StepForwardDatabase Instanz
     */
    @Provides
    @Singleton
    fun provideStepForwardDatabase(
        @ApplicationContext context: Context
    ): StepForwardDatabase {
        return Room.databaseBuilder(
            context,
            StepForwardDatabase::class.java,
            StepForwardDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    /**
     * Stellt das DailyActivityDao bereit.
     */
    @Provides
    @Singleton
    fun provideDailyActivityDao(database: StepForwardDatabase): DailyActivityDao {
        return database.dailyActivityDao()
    }

    /**
     * Stellt das AchievementDao bereit.
     */
    @Provides
    @Singleton
    fun provideAchievementDao(database: StepForwardDatabase): AchievementDao {
        return database.achievementDao()
    }

    /**
     * Stellt das UserProfileDao bereit.
     */
    @Provides
    @Singleton
    fun provideUserProfileDao(database: StepForwardDatabase): UserProfileDao {
        return database.userProfileDao()
    }
}
