package com.tracking.stepforward.data.fitnessMilestones

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tracking.stepforward.R

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Room-Datenbankklasse für die Verwaltung von Fitness-Meilensteinen und Achievements.
 * Implementiert das Singleton-Pattern und initialisiert die Datenbank automatisch
 * mit vordefinierten Achievements in verschiedenen Schwierigkeitsstufen.
 */
@Database(entities = [FitnessMilestone::class], version = 1, exportSchema = false)
abstract class FitnessMilestoneDatabase : RoomDatabase() {

    /**
     * Gibt das DAO für Achievement-Operationen zurück.
     *
     * @return Das FitnessMilestoneDao für Datenbankzugriffe
     */
    abstract fun achievementDao(): FitnessMilestoneDao

    companion object {
        @Volatile
        private var INSTANCE: FitnessMilestoneDatabase? = null

        /**
         * Gibt die Singleton-Instanz der Achievement-Datenbank zurück.
         * Erstellt die Datenbank thread-sicher und initialisiert sie automatisch
         * mit Standard-Achievements beim ersten Start.
         *
         * @param context Der Android-Kontext (wird als ApplicationContext verwendet)
         * @return Die Singleton-Instanz der FitnessMilestoneDatabase
         */
        fun getDatabase(context: Context): FitnessMilestoneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitnessMilestoneDatabase::class.java,
                    "achievement_database"
                )
                    .addCallback(AchievementDatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        /**
         * Database Callback für die automatische Initialisierung mit Standard-Achievements.
         * Wird nur beim ersten Erstellen der Datenbank ausgeführt.
         */
        private class AchievementDatabaseCallback(private val context: Context) : RoomDatabase.Callback() {

            /**
             * Wird beim ersten Erstellen der Datenbank aufgerufen.
             * Startet die asynchrone Befüllung mit Standard-Achievements.
             *
             * @param db Die SQLite-Datenbank-Instanz
             */
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database.achievementDao())
                    }
                }
            }

            /**
             * Befüllt die Datenbank mit vordefinierten Achievements.
             * Erstellt ein ausgewogenes Achievement-System mit 5 Leveln und verschiedenen
             * Kategorien (Einzelschritte, Streaks, Ziele).
             *
             * @param fitnessMilestoneDao Das DAO für Achievement-Operationen
             */
            private suspend fun populateDatabase(fitnessMilestoneDao: FitnessMilestoneDao) {
                val fitnessMilestones = listOf(
                    // Level 1 - Einstiegs-Achievements
                    FitnessMilestone(
                        title = "First Steps",
                        description = "Take your first 100 steps",
                        requiredSteps = 100,
                        iconResId = R.drawable.ic_refresh,
                        level = 1
                    ),
                    FitnessMilestone(
                        title = "Getting Started",
                        description = "Complete your first 1,000 steps",
                        requiredSteps = 1000,
                        iconResId = R.drawable.ic_refresh,
                        level = 1
                    ),
                    FitnessMilestone(
                        title = "Daily Goal Achieved",
                        description = "Reach your daily step goal for the first time",
                        requiredSteps = 10000,
                        iconResId = R.drawable.ic_refresh,
                        level = 1
                    ),

                    // Level 2 - Fortgeschrittene Anfänger
                    FitnessMilestone(
                        title = "Step Enthusiast",
                        description = "Complete 25,000 total steps",
                        requiredSteps = 25000,
                        iconResId = R.drawable.ic_refresh,
                        level = 2
                    ),
                    FitnessMilestone(
                        title = "Weekly Warrior",
                        description = "Reach your weekly step goal",
                        requiredSteps = 70000,
                        iconResId = R.drawable.ic_refresh,
                        level = 2
                    ),

                    // Level 3 - Regelmäßige Aktivität
                    FitnessMilestone(
                        title = "Consistent Stepper",
                        description = "Maintain a 3-day streak of reaching your daily goal",
                        requiredSteps = 30000,
                        iconResId = R.drawable.ic_refresh,
                        level = 3
                    ),
                    FitnessMilestone(
                        title = "Step Master",
                        description = "Complete 100,000 total steps",
                        requiredSteps = 100000,
                        iconResId = R.drawable.ic_refresh,
                        level = 3
                    ),

                    // Level 4 - Langzeit-Engagement
                    FitnessMilestone(
                        title = "Monthly Milestone",
                        description = "Reach your monthly step goal",
                        requiredSteps = 300000,
                        iconResId = R.drawable.ic_refresh,
                        level = 4
                    ),
                    FitnessMilestone(
                        title = "Week-Long Warrior",
                        description = "Maintain a 7-day streak of reaching your daily goal",
                        requiredSteps = 70000,
                        iconResId = R.drawable.ic_refresh,
                        level = 4
                    ),

                    // Level 5 - Experten-Level
                    FitnessMilestone(
                        title = "Step Champion",
                        description = "Complete 500,000 total steps",
                        requiredSteps = 500000,
                        iconResId = R.drawable.ic_refresh,
                        level = 5
                    ),
                    FitnessMilestone(
                        title = "Marathon Month",
                        description = "Maintain a 30-day streak of reaching your daily goal",
                        requiredSteps = 300000,
                        iconResId = R.drawable.ic_refresh,
                        level = 5
                    )
                )

                fitnessMilestoneDao.insertAll(fitnessMilestones)
            }
        }
    }
}