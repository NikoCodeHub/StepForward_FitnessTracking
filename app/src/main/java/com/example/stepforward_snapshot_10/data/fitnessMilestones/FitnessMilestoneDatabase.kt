package com.example.stepforward_snapshot_10.data.fitnessMilestones

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.stepforward_snapshot_10.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [FitnessMilestone::class], version = 1, exportSchema = false)
abstract class FitnessMilestoneDatabase : RoomDatabase() {

    abstract fun achievementDao(): FitnessMilestoneDao

    companion object {
        @Volatile
        private var INSTANCE: FitnessMilestoneDatabase? = null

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

        private class AchievementDatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database.achievementDao())
                    }
                }
            }

            // Pre-populate database with default achievements
            private suspend fun populateDatabase(fitnessMilestoneDao: FitnessMilestoneDao) {
                val fitnessMilestones = listOf(
                    // Level 1 Achievements
                    FitnessMilestone(
                        title = "First Steps",
                        description = "Take your first 100 steps",
                        requiredSteps = 100,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 1
                    ),
                    FitnessMilestone(
                        title = "Getting Started",
                        description = "Complete your first 1,000 steps",
                        requiredSteps = 1000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 1
                    ),
                    FitnessMilestone(
                        title = "Daily Goal Achieved",
                        description = "Reach your daily step goal for the first time",
                        requiredSteps = 10000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 1
                    ),

                    // Level 2 Achievements
                    FitnessMilestone(
                        title = "Step Enthusiast",
                        description = "Complete 25,000 total steps",
                        requiredSteps = 25000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 2
                    ),
                    FitnessMilestone(
                        title = "Weekly Warrior",
                        description = "Reach your weekly step goal",
                        requiredSteps = 70000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 2
                    ),

                    // Level 3 Achievements
                    FitnessMilestone(
                        title = "Consistent Stepper",
                        description = "Maintain a 3-day streak of reaching your daily goal",
                        requiredSteps = 30000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 3
                    ),
                    FitnessMilestone(
                        title = "Step Master",
                        description = "Complete 100,000 total steps",
                        requiredSteps = 100000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 3
                    ),

                    // Level 4 Achievements
                    FitnessMilestone(
                        title = "Monthly Milestone",
                        description = "Reach your monthly step goal",
                        requiredSteps = 300000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 4
                    ),
                    FitnessMilestone(
                        title = "Week-Long Warrior",
                        description = "Maintain a 7-day streak of reaching your daily goal",
                        requiredSteps = 70000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 4
                    ),

                    // Level 5 Achievements
                    FitnessMilestone(
                        title = "Step Champion",
                        description = "Complete 500,000 total steps",
                        requiredSteps = 500000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 5
                    ),
                    FitnessMilestone(
                        title = "Marathon Month",
                        description = "Maintain a 30-day streak of reaching your daily goal",
                        requiredSteps = 300000,
                        iconResId = R.drawable.ic_refresh, // Replace with appropriate icon
                        level = 5
                    )
                )

                fitnessMilestoneDao.insertAll(fitnessMilestones)
            }
        }
    }
}