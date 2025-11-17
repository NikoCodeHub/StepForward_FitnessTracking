package com.tracking.stepforward.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.tracking.stepforward.data.local.dao.AchievementDao
import com.tracking.stepforward.data.local.dao.DailyActivityDao
import com.tracking.stepforward.data.local.dao.UserProfileDao
import com.tracking.stepforward.data.local.entity.AchievementEntity
import com.tracking.stepforward.data.local.entity.DailyActivityEntity
import com.tracking.stepforward.data.local.entity.UserProfileEntity

/**
 * Zentrale Room-Datenbank für die StepForward-App.
 * Konsolidiert alle drei vorherigen Datenbanken in eine einzige für
 * bessere Performance und einfachere Verwaltung.
 *
 * Enthält:
 * - DailyActivityEntity: Schrittdaten und tägliche Aktivitäten
 * - AchievementEntity: Achievements und Meilensteine
 * - UserProfileEntity: Benutzerprofil und Gesundheitsdaten
 *
 * Version 1: Initiale konsolidierte Datenbank
 */
@Database(
    entities = [
        DailyActivityEntity::class,
        AchievementEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class StepForwardDatabase : RoomDatabase() {

    /**
     * DAO für tägliche Aktivitätsdaten.
     */
    abstract fun dailyActivityDao(): DailyActivityDao

    /**
     * DAO für Achievements und Meilensteine.
     */
    abstract fun achievementDao(): AchievementDao

    /**
     * DAO für das Benutzerprofil.
     */
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        /**
         * Name der Datenbank-Datei.
         */
        const val DATABASE_NAME = "stepforward_database"
    }
}
